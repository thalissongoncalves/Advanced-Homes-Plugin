package com.advancedhomes.listeners;

import com.advancedhomes.AdvancedHomesPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Event listener to handle teleportation cancellation on move/damage.
 */
public class TeleportListener implements Listener {

    private final AdvancedHomesPlugin plugin;
    // Map of active teleport tasks
    private static final Map<UUID, BukkitRunnable> activeTasks = new HashMap<>();

    public TeleportListener(AdvancedHomesPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Cancel teleport if player moves (x, y, or z).
     */
    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!event.hasChangedPosition()) return;
        if (plugin.getConfig().getBoolean("teleport.cancel-on.move", true)) {
            cancelTeleport(event.getPlayer());
        }
    }

    /**
     * Cancel teleport if player takes damage.
     */
    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (plugin.getConfig().getBoolean("teleport.cancel-on.damage", true)) {
                cancelTeleport(player);
            }
        }
    }

    /**
     * Cancel teleport if player interacts (clicks).
     */
    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (plugin.getConfig().getBoolean("teleport.cancel-on.interact", true)) {
            cancelTeleport(event.getPlayer());
        }
    }

    /**
     * Cancel teleport on logout.
     */
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        cancelTask(event.getPlayer().getUniqueId());
    }

    private void cancelTeleport(Player player) {
        if (activeTasks.containsKey(player.getUniqueId())) {
            cancelTask(player.getUniqueId());
            plugin.getMessages().send(player, "teleport-cancelled");
        }
    }

    public static void registerTask(UUID uuid, BukkitRunnable task) {
        cancelTask(uuid); // Ensure no duplicate tasks
        activeTasks.put(uuid, task);
    }

    public static void cancelTask(UUID uuid) {
        BukkitRunnable task = activeTasks.remove(uuid);
        if (task != null && !task.isCancelled()) {
            task.cancel();
        }
    }
}
