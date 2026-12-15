package me.kub0vvik.sgcore.listeners;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.PlayerNetworkUtil;
import me.kub0vvik.sgcore.utils.Utils;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.Map;

public class PlayerJoinListener implements Listener {
    private final Sgcore plugin;

    public PlayerJoinListener(Sgcore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.setJoinMessage(null);

        if(plugin.getMainConfig().getBoolean("join.broadcast_enabled")) {
            if(plugin.getMainConfig().getBoolean("join.broadcast_only_for_admin")) {
                Utils.sendMessageToPermission("sgcore.admin.playerinfo", plugin.getMainConfig().getMessage(
                        "join.broadcast_message",
                        Map.of("PLAYER", event.getPlayer().getName(),
                                "IP_ADDRESS", PlayerNetworkUtil.getIp(event.getPlayer()))));
                return;
            }
            String message = plugin.getMainConfig().getMessage(
                    "join.broadcast_message",
                    Map.of("PLAYER", event.getPlayer().getName(),
                           "IP_ADDRESS", PlayerNetworkUtil.getIp(event.getPlayer()))
            );

            event.getPlayer().getServer().broadcastMessage(message);
        }
    }
}
