package com.advancedhomes.listeners;

import com.advancedhomes.AdvancedHomesPlugin;
import com.advancedhomes.gui.AdvancedHomeHolder;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

/**
 * Global listener for all plugin GUIs, using AdvancedHomeHolder for identification.
 */
public class GUIListener implements Listener {

    private final AdvancedHomesPlugin plugin;

    public GUIListener(AdvancedHomesPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getInventory().getHolder() instanceof AdvancedHomeHolder holder) {
            // Cancel pickup
            event.setCancelled(true);
            
            // Route to appropriate handler
            switch (holder.type()) {
                case ADMIN_SETTINGS -> new com.advancedhomes.gui.AdminGUI(plugin, (org.bukkit.entity.Player) event.getWhoClicked()).handleClick(event);
                case PLAYER_HOMES -> {
                    com.advancedhomes.gui.HomesGUI.HomeContext ctx = (com.advancedhomes.gui.HomesGUI.HomeContext) holder.data();
                    new com.advancedhomes.gui.HomesGUI(plugin, (org.bukkit.entity.Player) event.getWhoClicked(), ctx.target(), ctx.page()).handleClick(event);
                }
                case PLAYER_BROWSER -> {
                    int page = (int) holder.data();
                    new com.advancedhomes.gui.PlayerBrowserGUI(plugin, (org.bukkit.entity.Player) event.getWhoClicked(), page).handleClick(event);
                }
            }
        }
    }
}
