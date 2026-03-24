package com.advancedhomes.gui;

import com.advancedhomes.AdvancedHomesPlugin;
import com.advancedhomes.utils.Messages;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author thalissondev
 * Browses online players for admin management with pagination.
 */
public class PlayerBrowserGUI {

    private final AdvancedHomesPlugin plugin;
    private final Player admin;
    private final int page;

    public PlayerBrowserGUI(AdvancedHomesPlugin plugin, Player admin) {
        this(plugin, admin, 0);
    }

    public PlayerBrowserGUI(AdvancedHomesPlugin plugin, Player admin, int page) {
        this.plugin = plugin;
        this.admin = admin;
        this.page = page;
    }

    public void open() {
        AdvancedHomeHolder holder = new AdvancedHomeHolder(AdvancedHomeHolder.GUIType.PLAYER_BROWSER, page);
        Inventory inv = Bukkit.createInventory(holder, 54, plugin.getMessages().parse(
                plugin.getMessages().getRaw("player-browser-title"), 
                Messages.Placeholder.of("page", page + 1)));

        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        int start = page * 45;
        int end = Math.min(start + 45, players.size());

        for (int i = start; i < end; i++) {
            Player p = players.get(i);
            
            ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) skull.getItemMeta();
            meta.setOwningPlayer(p);
            meta.displayName(plugin.getMessages().parse("<yellow>" + p.getName()));
            
            List<Component> lore = plugin.getMessages().parseList("player-browser-lore");
            meta.lore(lore);
            
            skull.setItemMeta(meta);
            inv.setItem(i - start, skull);
        }
        
        // Navigation Bar (Slot 45-53)
        if (page > 0) {
            inv.setItem(45, createItem(Material.ARROW, "gui-previous", List.of()));
        }

        // Back to Admin Menu
        inv.setItem(49, createItem(Material.DARK_OAK_DOOR, "gui-back", List.of()));

        if (end < players.size()) {
            inv.setItem(53, createItem(Material.ARROW, "gui-next", List.of()));
        }

        admin.openInventory(inv);
    }

    private ItemStack createItem(Material material, String key, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(plugin.getMessages().parse(plugin.getMessages().getRaw(key)));
        meta.lore(lore.stream().map(l -> plugin.getMessages().parse(l)).collect(Collectors.toList()));
        item.setItemMeta(meta);
        return item;
    }

    public void handleClick(InventoryClickEvent event) {
        ItemStack current = event.getCurrentItem();
        if (current == null || current.getType().isAir()) return;
        
        int slot = event.getSlot();

        if (slot == 45 && current.getType() == Material.ARROW) {
            new PlayerBrowserGUI(plugin, admin, page - 1).open();
            return;
        }

        if (slot == 53 && current.getType() == Material.ARROW) {
            new PlayerBrowserGUI(plugin, admin, page + 1).open();
            return;
        }

        if (slot == 49) {
            new AdminGUI(plugin, admin).open();
            return;
        }

        if (current.getType() == Material.PLAYER_HEAD) {
            SkullMeta meta = (SkullMeta) current.getItemMeta();
            if (meta != null && meta.getOwningPlayer() != null) {
                String playerName = meta.getOwningPlayer().getName();
                Player target = Bukkit.getPlayer(playerName != null ? playerName : "");
                if (target != null) {
                    new HomesGUI(plugin, admin, target).open();
                }
            }
        }
    }
}
