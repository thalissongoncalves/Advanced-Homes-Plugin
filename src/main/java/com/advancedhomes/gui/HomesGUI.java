package com.advancedhomes.gui;

import com.advancedhomes.AdvancedHomesPlugin;
import com.advancedhomes.data.Home;
import com.advancedhomes.utils.Messages;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author thalissondev
 * Handles the graphical interface for listing and managing homes with pagination and back buttons.
 */
public class HomesGUI {

    private final AdvancedHomesPlugin plugin;
    private final Player viewer;
    private final Player target;
    private final int page;

    /** context record for the inventory holder */
    public record HomeContext(Player target, int page) {}

    public HomesGUI(AdvancedHomesPlugin plugin, Player viewer) {
        this(plugin, viewer, viewer, 0);
    }

    public HomesGUI(AdvancedHomesPlugin plugin, Player viewer, Player target) {
        this(plugin, viewer, target, 0);
    }

    public HomesGUI(AdvancedHomesPlugin plugin, Player viewer, Player target, int page) {
        this.plugin = plugin;
        this.viewer = viewer;
        this.target = target;
        this.page = page;
    }

    public void open() {
        int rows = 6;
        Component title;
        if (viewer != target) {
            title = plugin.getMessages().parse(plugin.getMessages().getRaw("homes-gui-admin-title"), 
                    Messages.Placeholder.of("player", target.getName()),
                    Messages.Placeholder.of("page", page + 1));
        } else {
            title = plugin.getMessages().parse("<gradient:#FF5555:#FFAA00>My Saved Homes</gradient> (Pág " + (page + 1) + ")");
        }
        
        HomeContext context = new HomeContext(target, page);
        AdvancedHomeHolder holder = new AdvancedHomeHolder(AdvancedHomeHolder.GUIType.PLAYER_HOMES, context);
        Inventory inv = Bukkit.createInventory(holder, rows * 9, title);

        List<Home> homes = new ArrayList<>(plugin.getHomeManager().getHomes(target.getUniqueId()).values());
        Material homeIcon = Material.valueOf(plugin.getConfig().getString("gui.home-icon", "PAPER"));

        int start = page * 45;
        int end = Math.min(start + 45, homes.size());
        org.bukkit.NamespacedKey key = new org.bukkit.NamespacedKey(plugin, "home-name");

        for (int i = start; i < end; i++) {
            Home home = homes.get(i);
            ItemStack item = new ItemStack(homeIcon);
            ItemMeta meta = item.getItemMeta();
            meta.displayName(plugin.getMessages().parse("<yellow>" + home.name()));
            
            List<Component> lore = plugin.getMessages().parseList("gui-home-lore",
                    Messages.Placeholder.of("world", home.worldName()),
                    Messages.Placeholder.of("x", (int) home.x()),
                    Messages.Placeholder.of("y", (int) home.y()),
                    Messages.Placeholder.of("z", (int) home.z())
            );
            meta.lore(lore);
            meta.getPersistentDataContainer().set(key, org.bukkit.persistence.PersistentDataType.STRING, home.name());
            item.setItemMeta(meta);
            inv.setItem(i - start, item);
        }

        // Navigation
        if (page > 0) {
            inv.setItem(45, createItem(Material.ARROW, "gui-previous", List.of()));
        }
        
        // Back Button Logic
        if (viewer != target) {
            // If admin viewing others, back to player browser
            inv.setItem(49, createItem(Material.DARK_OAK_DOOR, "homes-gui-back-admin", List.of()));
        } else {
            // Normal player just close
            inv.setItem(49, createItem(Material.BARRIER, "admin-close-name", List.of()));
        }

        // Player specific cooldown (for admins)
        if (viewer.hasPermission("advancedhomes.admin")) {
            int currentCd = plugin.getHomeManager().getPlayerCooldown(target.getUniqueId());
            inv.setItem(48, createItem(Material.CLOCK, "homes-gui-edit-cooldown-name", 
                plugin.getMessages().getRaw("homes-gui-edit-cooldown-lore"),
                Messages.Placeholder.of("cooldown", currentCd == -1 ? (isPortuguese() ? "Global" : "Global") : currentCd)));
        }

        if (end < homes.size()) {
            inv.setItem(53, createItem(Material.ARROW, "gui-next", List.of()));
        }

        viewer.openInventory(inv);
    }

    private boolean isPortuguese() {
        return plugin.getConfig().getString("language", "en").equalsIgnoreCase("br");
    }

    private ItemStack createItem(Material material, String keyOrText, List<String> lore) {
        String name = plugin.getMessages().getRaw(keyOrText);
        if (name.isEmpty()) name = keyOrText; // Fallback to raw text if not a key

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(plugin.getMessages().parse(name));
        meta.lore(lore.stream().map(l -> plugin.getMessages().parse(l)).collect(Collectors.toList()));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createItem(Material material, String key, String loreKey, Messages.Placeholder... placeholders) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(plugin.getMessages().parse(plugin.getMessages().getRaw(key)));
        meta.lore(plugin.getMessages().parseList(loreKey, placeholders));
        item.setItemMeta(meta);
        return item;
    }

    public void handleClick(InventoryClickEvent event) {
        ItemStack current = event.getCurrentItem();
        if (current == null || current.getType().isAir()) return;

        int slot = event.getSlot();
        if (slot == 45 && current.getType() == Material.ARROW) {
            new HomesGUI(plugin, viewer, target, page - 1).open();
            return;
        }
        if (slot == 53 && current.getType() == Material.ARROW) {
            new HomesGUI(plugin, viewer, target, page + 1).open();
            return;
        }
        if (slot == 49) {
            if (viewer != target) {
                new PlayerBrowserGUI(plugin, viewer).open();
            } else {
                viewer.closeInventory();
            }
            return;
        }

        // Handle Player Cooldown Edit
        if (slot == 48 && viewer.hasPermission("advancedhomes.admin")) {
            String prompt = isPortuguese() ? "Digite o cooldown para " + target.getName() + " (segundos, -1 para global):" : "Enter cooldown for " + target.getName() + " (seconds, -1 for global):";
            plugin.getChatInputListener().expectInput(viewer, prompt, input -> {
                try {
                    int cd = Integer.parseInt(input);
                    plugin.getHomeManager().setPlayerCooldown(target.getUniqueId(), cd);
                    String msg = isPortuguese() ? "<green>✓ Cooldown para " + target.getName() + " definido como: " + (cd == -1 ? "Global" : cd + "s") : "<green>✓ Cooldown for " + target.getName() + " set to: " + (cd == -1 ? "Global" : cd + "s");
                    viewer.sendMessage(plugin.getMessages().parse(msg));
                } catch (NumberFormatException e) {
                    viewer.sendMessage(plugin.getMessages().parse(isPortuguese() ? "<red>❌ Número inválido." : "<red>❌ Invalid number."));
                }
                new HomesGUI(plugin, viewer, target, page).open();
            }, () -> new HomesGUI(plugin, viewer, target, page).open());
            return;
        }

        org.bukkit.NamespacedKey key = new org.bukkit.NamespacedKey(plugin, "home-name");
        if (!current.hasItemMeta()) return;
        String homeName = current.getItemMeta().getPersistentDataContainer().get(key, org.bukkit.persistence.PersistentDataType.STRING);

        if (homeName == null) return;

        if (event.isShiftClick()) {
            plugin.getHomeManager().deleteHome(target.getUniqueId(), homeName);
            viewer.sendMessage(plugin.getMessages().parse(isPortuguese() ? "<red>✓ Home de " + (viewer == target ? "" : target.getName() + " ") + "excluída: " + homeName : "<red>✓ Deleted " + (viewer == target ? "" : target.getName() + "'s ") + "home: " + homeName));
            new HomesGUI(plugin, viewer, target, page).open();
        } else {
            viewer.closeInventory();
            Home home = plugin.getHomeManager().getHome(target.getUniqueId(), homeName);
            if (home != null) {
                viewer.teleport(home.toLocation());
                viewer.sendMessage(plugin.getMessages().parse(isPortuguese() ? "<green>✓ Teleportado para home " + (viewer == target ? "" : "de " + target.getName() + " ") + ": " + homeName : "<green>✓ Teleported to " + (viewer == target ? "" : target.getName() + "'s ") + "home: " + homeName));
            }
        }
    }
}
