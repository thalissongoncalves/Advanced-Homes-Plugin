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

import java.util.List;

/**
 * @author thalissondev
 * Administrative GUI for plugin configuration and task execution.
 */
public class AdminGUI {

    private final AdvancedHomesPlugin plugin;
    private final Player player;

    public AdminGUI(AdvancedHomesPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    public void open() {
        AdvancedHomeHolder holder = new AdvancedHomeHolder(AdvancedHomeHolder.GUIType.ADMIN_SETTINGS, null);
        Inventory inv = Bukkit.createInventory(holder, 27,
                plugin.getMessages().parse(plugin.getMessages().getRaw("admin-gui-title")));

        // Slot 25: Reload Plugin
        inv.setItem(25, createItem(Material.KNOWLEDGE_BOOK, "admin-reload-name", "admin-reload-lore"));

        // Slot 1: Teleport Delay
        int currentDelay = plugin.getConfig().getInt("teleport.delay", 3);
        inv.setItem(1, createItem(Material.RECOVERY_COMPASS, "admin-delay-name", "admin-delay-lore",
                Messages.Placeholder.of("delay", currentDelay)));

        // Slot 2: Economy Toggle
        boolean econEnabled = plugin.getConfig().getBoolean("economy.enabled", true);
        inv.setItem(2, createItem(econEnabled ? Material.GOLD_INGOT : Material.BARRIER,
                "admin-econ-name", "admin-econ-lore",
                Messages.Placeholder.of("status", econEnabled ? (isPortuguese() ? "Ativado" : "Enabled") : (isPortuguese() ? "Desativado" : "Disabled"))));

        // Slot 3: Teleport Cost
        double currentCost = plugin.getConfig().getDouble("economy.cost", 500.0);
        inv.setItem(3, createItem(Material.GOLD_NUGGET, "admin-cost-name", "admin-cost-lore",
                Messages.Placeholder.of("cost", currentCost)));

        // Slot 4: Manage Player Homes
        inv.setItem(4, createItem(Material.PLAYER_HEAD, "admin-manage-name", "admin-manage-lore"));

        // Slot 5: Clear Home Cache
        inv.setItem(5, createItem(Material.TNT, "admin-cache-name", "admin-cache-lore"));

        // Slot 6: Global Cooldown
        int currentCooldown = plugin.getConfig().getInt("teleport.cooldown", 120);
        inv.setItem(6, createItem(Material.CLOCK, "admin-cooldown-name", "admin-cooldown-lore",
                Messages.Placeholder.of("cooldown", currentCooldown)));

        // Slot 7: Language Selector
        String lang = plugin.getConfig().getString("language", "en");
        inv.setItem(7, createItem(Material.PAPER, "admin-lang-name", "admin-lang-lore",
                Messages.Placeholder.of("lang", lang.equalsIgnoreCase("br") ? "Português (BR)" : "English (US)")));

        // Slot 26: Close Menu
        inv.setItem(26, createItem(Material.BARRIER, "admin-close-name", ""));

        player.openInventory(inv);
    }

    private boolean isPortuguese() {
        return plugin.getConfig().getString("language", "en").equalsIgnoreCase("br");
    }

    private ItemStack createItem(Material material, String nameKey, String loreKey, Messages.Placeholder... placeholders) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        
        meta.displayName(plugin.getMessages().parse(plugin.getMessages().getRaw(nameKey)));
        
        if (loreKey != null && !loreKey.isEmpty()) {
            List<Component> lore = plugin.getMessages().parseList(loreKey, placeholders);
            meta.lore(lore);
        }

        item.setItemMeta(meta);
        return item;
    }

    public void handleClick(InventoryClickEvent event) {
        ItemStack current = event.getCurrentItem();
        if (current == null || current.getType().isAir())
            return;

        switch (event.getSlot()) {
            case 25 -> { // Reload
                plugin.reloadPlugin();
                player.sendMessage(plugin.getMessages().parse(plugin.getMessages().getRaw("reloaded")));
                open(); // Refresh GUI
            }
            case 1 -> { // Cycle Delay
                int delay = plugin.getConfig().getInt("teleport.delay", 3);
                int nextDelay = switch (delay) {
                    case 0 -> 3;
                    case 3 -> 5;
                    case 5 -> 10;
                    default -> 0;
                };
                plugin.getConfig().set("teleport.delay", nextDelay);
                plugin.saveConfig();
                open();
            }
            case 2 -> { // Toggle Economy
                boolean currentEcon = plugin.getConfig().getBoolean("economy.enabled", true);
                plugin.getConfig().set("economy.enabled", !currentEcon);
                plugin.saveConfig();
                open();
            }
            case 3 -> { // Custom Cost
                String prompt = isPortuguese() ? "Digite o novo custo do teleporte (número):" : "Enter new teleport cost (number):";
                plugin.getChatInputListener().expectInput(player, prompt, input -> {
                    try {
                        double cost = Double.parseDouble(input);
                        plugin.getConfig().set("economy.cost", cost);
                        plugin.saveConfig();
                        String msg = isPortuguese() ? "<green>✓ Custo definido para: " + cost : "<green>✓ Cost set to: " + cost;
                        player.sendMessage(plugin.getMessages().parse(msg));
                    } catch (NumberFormatException e) {
                        String msg = isPortuguese() ? "<red>❌ Número inválido." : "<red>❌ Invalid number.";
                        player.sendMessage(plugin.getMessages().parse(msg));
                    }
                    open();
                }, this::open);
            }
            case 4 -> new PlayerBrowserGUI(plugin, player).open(); // Browse Players
            case 5 -> { // Clear Cache
                plugin.getHomeManager().clearCache();
                String msg = isPortuguese() ? "<green>✓ Cache de homes limpo." : "<green>✓ Homes cache cleared.";
                player.sendMessage(plugin.getMessages().parse(msg));
                player.closeInventory();
            }
            case 6 -> { // Custom Global Cooldown
                String prompt = isPortuguese() ? "Digite o novo cooldown global (segundos):" : "Enter new global cooldown (seconds):";
                plugin.getChatInputListener().expectInput(player, prompt, input -> {
                    try {
                        int cooldown = Integer.parseInt(input);
                        plugin.getConfig().set("teleport.cooldown", cooldown);
                        plugin.saveConfig();
                        String msg = isPortuguese() ? "<green>✓ Cooldown global definido para: " + cooldown + "s" : "<green>✓ Global cooldown set to: " + cooldown + "s";
                        player.sendMessage(plugin.getMessages().parse(msg));
                    } catch (NumberFormatException e) {
                        String msg = isPortuguese() ? "<red>❌ Número inválido." : "<red>❌ Invalid number.";
                        player.sendMessage(plugin.getMessages().parse(msg));
                    }
                    open();
                }, this::open);
            }
            case 7 -> { // Toggle Language
                String curLang = plugin.getConfig().getString("language", "en");
                String nextLang = curLang.equalsIgnoreCase("en") ? "br" : "en";
                plugin.getConfig().set("language", nextLang);
                plugin.saveConfig();
                plugin.loadLangFile();
                player.sendMessage(plugin.getMessages().parse(plugin.getMessages().getRaw("reloaded")));
                open();
            }
            case 26 -> player.closeInventory(); // Close
        }
    }
}
