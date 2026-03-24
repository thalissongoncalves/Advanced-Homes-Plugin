package com.advancedhomes.commands;

import com.advancedhomes.AdvancedHomesPlugin;
import com.advancedhomes.data.Home;
import com.advancedhomes.utils.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * @author thalissondev
 * Handles /delhome [name] command.
 */
public class DelHomeCommand implements CommandExecutor {

    private final AdvancedHomesPlugin plugin;

    public DelHomeCommand(AdvancedHomesPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "only-players");
            return true;
        }

        if (!player.hasPermission("advancedhomes.delhome")) {
            plugin.getMessages().send(player, "no-permission");
            return true;
        }

        String homeName = (args.length > 0) ? args[0] : "home";
        if (plugin.getHomeManager().deleteHome(player.getUniqueId(), homeName)) {
            plugin.getMessages().send(player, "home-deleted", Messages.Placeholder.of("home", homeName));
        } else {
            plugin.getMessages().send(player, "home-not-found", Messages.Placeholder.of("home", homeName));
        }

        return true;
    }
}
