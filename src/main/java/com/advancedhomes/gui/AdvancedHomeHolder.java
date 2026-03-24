package com.advancedhomes.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

/**
 * Custom InventoryHolder to identify our plugin's GUIs safely.
 */
public record AdvancedHomeHolder(GUIType type, Object data) implements InventoryHolder {
    
    @Override
    public @NotNull Inventory getInventory() {
        return null; // Not needed for identification
    }

    public enum GUIType {
        ADMIN_SETTINGS,
        PLAYER_HOMES,
        PLAYER_BROWSER
    }
}
