package com.advancedhomes.listeners;

import com.advancedhomes.AdvancedHomesPlugin;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * @author thalissondev
 * Utility listener to capture chat input from players for GUI settings.
 * Designed to be generic and reusable across different GUIs.
 */
public class ChatInputListener implements Listener {

    private final AdvancedHomesPlugin plugin;
    private final Map<UUID, UserInputRequest> pendingInputs = new HashMap<>();

    /** Model for tracking input requests */
    private record UserInputRequest(Consumer<String> callback, Runnable onCancel) {}

    public ChatInputListener(AdvancedHomesPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Blocks next chat message and executes a callback.
     * @param player The player to listen to.
     * @param prompt Instructions sent to the player.
     * @param callback Logic to run with the message.
     * @param onCancel Logic to run if the player cancels.
     */
    public void expectInput(Player player, String prompt, Consumer<String> callback, Runnable onCancel) {
        player.closeInventory();
        player.sendMessage(plugin.getMessages().parse("<yellow>✏ <bold>INPUT REQUIRED:</bold> <white>" + prompt));
        player.sendMessage(plugin.getMessages().parse("<gray>Type '<red>cancel<gray>' to abort."));
        pendingInputs.put(player.getUniqueId(), new UserInputRequest(callback, onCancel));
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        if (!pendingInputs.containsKey(player.getUniqueId())) return;

        event.setCancelled(true);
        UserInputRequest request = pendingInputs.remove(player.getUniqueId());
        String message = PlainTextComponentSerializer.plainText().serialize(event.message()).trim();

        if (message.equalsIgnoreCase("cancel")) {
            player.sendMessage(plugin.getMessages().parse("<red>❌ Action cancelled."));
            if (request.onCancel != null) {
                Bukkit.getScheduler().runTask(plugin, request.onCancel);
            }
            return;
        }

        // Return to main thread to execution
        Bukkit.getScheduler().runTask(plugin, () -> request.callback.accept(message));
    }
}
