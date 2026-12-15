
package me.kub0vvik.sgcore.listeners;

import me.kub0vvik.sgcore.Sgcore;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.entity.Player;

public class ChatListener implements Listener {

    private final Sgcore plugin;

    public ChatListener(Sgcore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {

        if (plugin.getMainConfig().getConfig()
                .getBoolean("chat.enabled", true)) {
            return;
        }

        Player player = event.getPlayer();

        if (player.hasPermission("sgcore.chat.bypass")) {
            return;
        }

        event.setCancelled(true);

        player.sendMessage(
                plugin.getMainConfig().getMessage(
                        "commands.chat.chat-disabled"
                )
        );
    }
}
