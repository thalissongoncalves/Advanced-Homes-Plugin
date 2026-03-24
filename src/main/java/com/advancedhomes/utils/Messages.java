package com.advancedhomes.utils;

import com.advancedhomes.AdvancedHomesPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author thalissondev
 * Utility for parsing and sending messages with Adventure MiniMessage API.
 */
public class Messages {

    private final AdvancedHomesPlugin plugin;
    private final MiniMessage miniMessage;

    public Messages(AdvancedHomesPlugin plugin) {
        this.plugin = plugin;
        this.miniMessage = MiniMessage.miniMessage();
    }

    /**
     * Parse a message with placeholders and send it.
     */
    public void send(CommandSender sender, String key, Placeholder... placeholders) {
        String template = getRaw(key);
        if (template.isEmpty()) return;

        Component message = parse(template, placeholders);
        Component prefix = parse(getRaw("prefix"));

        sender.sendMessage(prefix.append(message));
    }

    /**
     * Parse a raw string with placeholders into a Component.
     */
    public Component parse(String text, Placeholder... placeholders) {
        if (text == null || text.isEmpty()) return Component.empty();
        
        String result = text;
        for (Placeholder p : placeholders) {
            result = result.replace("[" + p.key() + "]", p.value());
        }
        return miniMessage.deserialize(result);
    }

    /**
     * Parse a list of strings into a list of Components.
     */
    public List<Component> parseList(String key, Placeholder... placeholders) {
        List<String> rawList = plugin.getLang().getStringList(key);
        if (rawList.isEmpty()) {
            // Fallback or return empty list
            return List.of();
        }
        return rawList.stream()
                .map(line -> parse(line, placeholders))
                .collect(Collectors.toList());
    }

    /**
     * Get a raw string from lang.yml with a safer fallback.
     */
    public String getRaw(String key) {
        String val = plugin.getLang().getString(key);
        if (val == null || val.isEmpty()) {
            // If key is missing, return the key itself so we can debug it
            return key; 
        }
        return val;
    }

    /**
     * Simplified placeholder record.
     */
    public record Placeholder(String key, String value) {
        public static Placeholder of(String key, Object value) {
            return new Placeholder(key, String.valueOf(value));
        }
    }
}
