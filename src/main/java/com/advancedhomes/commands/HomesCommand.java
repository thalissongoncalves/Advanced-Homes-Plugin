package com.advancedhomes.commands;

import com.advancedhomes.AdvancedHomesPlugin;
import com.advancedhomes.gui.HomesGUI;
import com.advancedhomes.utils.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * @author thalissondev
 * Handles /homes [reload] command.
 */
public class HomesCommand implements CommandExecutor {

    private final AdvancedHomesPlugin plugin;

    public HomesCommand(AdvancedHomesPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        // Multi-argument handling: Admin GUI
        if (args.length > 0 && args[0].equalsIgnoreCase("admin")) {
            if (!(sender instanceof Player player)) {
                plugin.getMessages().send(sender, "only-players");
                return true;
            }
            if (!player.hasPermission("advancedhomes.admin")) {
                plugin.getMessages().send(player, "no-permission");
                return true;
            }
            
            // Open Admin/Settings GUI
            new com.advancedhomes.gui.AdminGUI(plugin, player).open();
            return true;
        }

        // Admin: Reload config
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (sender.hasPermission("advancedhomes.admin")) {
                plugin.reloadPlugin();
                plugin.getMessages().send(sender, "reloaded");
                return true;
            }
        }

        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "only-players");
            return true;
        }

        if (!player.hasPermission("advancedhomes.use")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }

        // Open Personal Homes GUI
        new HomesGUI(plugin, player).open();

        return true;
    }
}
