package com.advancedhomes.commands;

import com.advancedhomes.AdvancedHomesPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Provides tab completion for home-related commands.
 */
public class HomeTabCompleter implements TabCompleter {

    private final AdvancedHomesPlugin plugin;

    public HomeTabCompleter(AdvancedHomesPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) return List.of();

        List<String> suggestions = new ArrayList<>();
        String cmdName = command.getName().toLowerCase();

        if (args.length == 1) {
            switch (cmdName) {
                case "home", "delhome" -> {
                    // Suggest player's own homes
                    suggestions.addAll(plugin.getHomeManager().getHomes(player.getUniqueId()).keySet());
                }
                case "homes" -> {
                    // Suggest subcommands
                    suggestions.add("reload");
                    if (player.hasPermission("advancedhomes.admin")) {
                        suggestions.add("admin");
                    }
                }
                case "sethome" -> {
                    suggestions.add("home");
                }
            }
            
            // Filter by current input
            return suggestions.stream()
                    .filter(s -> s.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        return List.of();
    }
}
