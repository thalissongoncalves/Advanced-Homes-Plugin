package com.advancedhomes.commands;

import com.advancedhomes.AdvancedHomesPlugin;
import com.advancedhomes.data.Home;
import com.advancedhomes.listeners.TeleportListener;
import com.advancedhomes.managers.EconomyManager;
import com.advancedhomes.utils.Messages;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author thalissondev
 * Handles /home [name] command.
 */
public class HomeCommand implements CommandExecutor {

    private final AdvancedHomesPlugin plugin;
    // Map<PlayerUUID, LastUsedMs>
    private final ConcurrentHashMap<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    public HomeCommand(AdvancedHomesPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "only-players");
            return true;
        }

        if (!player.hasPermission("advancedhomes.use")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }

        String homeName = (args.length > 0) ? args[0] : "home";
        Home home = plugin.getHomeManager().getHome(player.getUniqueId(), homeName);

        if (home == null) {
            plugin.getMessages().send(player, "home-not-found", Messages.Placeholder.of("home", homeName));
            return true;
        }

        Location loc = home.toLocation();
        if (loc == null) {
            plugin.getMessages().send(player, "world-blacklisted");
            return true;
        }

        // Cooldown Check
        if (isStillInCooldown(player)) {
            long remaining = getRemainingCooldown(player);
            plugin.getMessages().send(player, "teleport-cooldown", Messages.Placeholder.of("cooldown", remaining));
            return true;
        }

        // Economy Check
        EconomyManager econ = plugin.getEconomyManager();
        double cost = plugin.getConfig().getDouble("economy.cost", 500.0);
        if (econ.isEconomyEnabled() && !player.hasPermission("advancedhomes.admin")) {
            if (!econ.hasEnough(player.getUniqueId(), cost)) {
                plugin.getMessages().send(player, "not-enough-money", Messages.Placeholder.of("cost", econ.format(cost)));
                return true;
            }
        }

        // Start Teleport Logic
        startTeleportProcess(player, home, cost);

        return true;
    }

    private void startTeleportProcess(Player player, Home home, double cost) {
        int delay = plugin.getConfig().getInt("teleport.delay", 3);

        if (delay <= 0 || player.hasPermission("advancedhomes.admin")) {
            performTeleport(player, home, cost);
            return;
        }

        plugin.getMessages().send(player, "teleport-started",
                Messages.Placeholder.of("home", home.name()),
                Messages.Placeholder.of("delay", delay)
        );

        // Record player location for movement check if configured
        BukkitRunnable task = new BukkitRunnable() {
            int count = delay;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    this.cancel();
                    TeleportListener.cancelTask(player.getUniqueId());
                    return;
                }

                if (count <= 0) {
                    performTeleport(player, home, cost);
                    TeleportListener.cancelTask(player.getUniqueId());
                    this.cancel();
                    return;
                }

                // Effects during delay count down
                plugin.getParticleUtils().spawnTeleportEffects(player);
                count--;
            }
        };

        task.runTaskTimer(plugin, 0, 20L); // Execute every second
        TeleportListener.registerTask(player.getUniqueId(), task);
    }

    private void performTeleport(Player player, Home home, double cost) {
        EconomyManager econ = plugin.getEconomyManager();
        if (econ.isEconomyEnabled() && !player.hasPermission("advancedhomes.admin")) {
            if (econ.withdraw(player.getUniqueId(), cost)) {
                plugin.getMessages().send(player, "teleport-economy", Messages.Placeholder.of("cost", econ.format(cost)));
            }
        }

        player.teleport(home.toLocation());
        plugin.getParticleUtils().spawnTeleportEffects(player);
        plugin.getMessages().send(player, "teleport-success", Messages.Placeholder.of("home", home.name()));

        // Start Cooldown
        if (!player.hasPermission("advancedhomes.admin")) {
            cooldowns.put(player.getUniqueId(), System.currentTimeMillis());
        }
    }

    private boolean isStillInCooldown(Player player) {
        if (player.hasPermission("advancedhomes.admin")) return false;
        if (!cooldowns.containsKey(player.getUniqueId())) return false;

        long elapsed = (System.currentTimeMillis() - cooldowns.get(player.getUniqueId())) / 1000;
        return elapsed < plugin.getHomeManager().getPlayerCooldown(player.getUniqueId());
    }

    private long getRemainingCooldown(Player player) {
        long elapsed = (System.currentTimeMillis() - cooldowns.get(player.getUniqueId())) / 1000;
        int cooldown = plugin.getHomeManager().getPlayerCooldown(player.getUniqueId());
        return cooldown - elapsed;
    }
}
