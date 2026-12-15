
package me.kub0vvik.sgcore.commands.admin;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.utils.Utils;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import me.kub0vvik.sgcore.utils.ChatUtil;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class ChatCmd extends CommandBase {

    private final Sgcore plugin;

    public ChatCmd(Sgcore plugin) {
        super(
                "chat",
                "Komenda do zarzadzania czatem!",
                "/chat <on/off/clear> [powod]",
                "sgcore.mod",
                false,
                1, 2
        );

        this.plugin = plugin;
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {

        String action = args[0].toLowerCase();

        switch (action) {

            case "on" -> {

                plugin.getMainConfig().getConfig()
                        .set("chat.enabled", true);

                plugin.getMainConfig().save();

                Utils.broadcast(
                        plugin.getMainConfig().getStringList(
                                "commands.chat.enabled"
                        )
                );

                for (Player player : Bukkit.getOnlinePlayers()) {
                    Utils.playSound(player, Sound.BLOCK_NOTE_BLOCK_PLING);
                }

                Logger.Out(Logger.LogType._SUCCESS, plugin.getMainConfig().getMessage("commands.chat.success_enabled"), sender);
            }

            case "off" -> {

                String reason = args.length >= 2
                        ? String.join(" ", args).substring(4).trim()
                        : "Brak powodu";

                plugin.getMainConfig().getConfig()
                        .set("chat.enabled", false);

                plugin.getMainConfig().save();

                for (Player player : Bukkit.getOnlinePlayers()) {
                    Utils.playSound(player, Sound.BLOCK_NOTE_BLOCK_PLING);
                }

                String message = plugin.getMainConfig().getMessage(
                        "commands.chat.disabled",
                        Map.of(
                                "REASON", reason,
                                "ADMIN", sender.getName()
                        )
                );

                Bukkit.broadcastMessage(message);

                Logger.Out(Logger.LogType._SUCCESS, plugin.getMainConfig().getMessage("commands.chat.success_disabled"), sender);
            }

            case "clear" -> {

                for (Player player : Bukkit.getOnlinePlayers()) {
                    for (int i = 0; i < 100; i++) {
                        player.sendMessage("");
                    }

                    Utils.playSound(player, Sound.ENTITY_PLAYER_LEVELUP);
                }

                Utils.broadcast(
                        plugin.getMainConfig().getStringList(
                                "commands.chat.cleared"
                        )
                );

                Logger.Out(Logger.LogType._SUCCESS, plugin.getMainConfig().getMessage("commands.chat.success_cleared"), sender);
            }

            default -> sender.sendMessage(
                    ChatUtil.color("&cPoprawne użycie: &7/chat <on/off/clear> [powod]")
            );
        }
    }
}
