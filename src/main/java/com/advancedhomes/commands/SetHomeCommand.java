package com.advancedhomes.commands;

import com.advancedhomes.AdvancedHomesPlugin;
import com.advancedhomes.managers.HomeManager;
import com.advancedhomes.utils.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;

/**
 * @author thalissondev
 * Handles /sethome [name] command.
 */
public class SetHomeCommand implements CommandExecutor {

    private final AdvancedHomesPlugin plugin;

    public SetHomeCommand(AdvancedHomesPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "only-players");
            return true;
        }

        if (!player.hasPermission("advancedhomes.sethome")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }

        // Check if world is blacklisted
        if (plugin.getConfig().getStringList("blacklisted-worlds").contains(player.getWorld().getName())) {
            plugin.getMessages().send(player, "world-blacklisted");
            return true;
        }

        String homeName = (args.length > 0) ? args[0] : "home";
        HomeManager hm = plugin.getHomeManager();

        // Check for limit
        if (hm.getHome(player.getUniqueId(), homeName) == null) { // Only check limit if it's a NEW home
            int currentHomes = hm.getHomes(player.getUniqueId()).size();
            int limit = getPlayerLimit(player);

            if (limit != -1 && currentHomes >= limit) {
                plugin.getMessages().send(player, "home-limit-reached", Messages.Placeholder.of("limit", limit));
                return true;
            }
        }

        // Set or update the home
        hm.setHome(player.getUniqueId(), homeName, player.getLocation());
        plugin.getMessages().send(player, "home-set", Messages.Placeholder.of("home", homeName));

        return true;
    }

    /**
     * Determines the maximum number of homes a player can have.
     */
    private int getPlayerLimit(Player player) {
        if (player.isOp() || player.hasPermission("advancedhomes.admin")) return -1;

        int max = plugin.getConfig().getInt("home-limits.default", 3);
        Set<String> groups = plugin.getConfig().getConfigurationSection("home-limits").getKeys(false);

        for (String group : groups) {
            if (player.hasPermission("advancedhomes.limit." + group)) {
                int limit = plugin.getConfig().getInt("home-limits." + group);
                if (limit == -1) return -1; // Unlimited
                if (limit > max) max = limit; // Get the highest limit
            }
        }

        return max;
    }
}
