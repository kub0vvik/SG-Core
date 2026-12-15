
package me.kub0vvik.sgcore.commands.admin;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.utils.Utils;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import me.kub0vvik.sgcore.utils.ChatUtil;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class BroadcastCmd extends CommandBase {

    private final Sgcore plugin;

    public BroadcastCmd(Sgcore plugin) {
        super(
                "bc",
                "Komenda do wysylania broadcastow!",
                "/bc [title/subtitle/chat/actionbar] [wiadomosc]",
                "sgcore.admin.bc",
                false,
                2, 2
        );

        this.plugin = plugin;
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {

        String type = args[0].toLowerCase();
        String message = String.join(" ", args);
        message = message.substring(type.length()).trim();

        if (message.isEmpty()) {
            Logger.Out(Logger.LogType._ERROR, plugin.getMainConfig().getMessage("commands.broadcast.error_empty_message"), sender);
            return;
        }

        switch (type) {

            case "chat" -> {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    Utils.playSound(player, Sound.BLOCK_NOTE_BLOCK_PLING);
                }
                Utils.broadcast(plugin.getMainConfig().getStringList("commands.broadcast.types.chat"), Map.of("MESSAGE", message));
            }

            case "title" -> {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    Utils.playSound(player, Sound.BLOCK_NOTE_BLOCK_PLING);
                    Utils.sendTitle(player, message, plugin.getMainConfig().getMessage("commands.broadcast.types.broadcast_subtitle"));
                }
            }

            case "subtitle" -> {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    Utils.playSound(player, Sound.BLOCK_NOTE_BLOCK_PLING);
                    Utils.sendTitle(player, plugin.getMainConfig().getMessage("commands.broadcast.types.broadcast_title"), message);
                }
            }

            case "actionbar" -> {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    Utils.playSound(player, Sound.BLOCK_NOTE_BLOCK_PLING);
                    Utils.sendActionBar(player, plugin.getMainConfig().getMessage("commands.broadcast.types.actionbar", Map.of("MESSAGE", message)));
                }
            }

            default -> {
                Logger.Out(Logger.LogType._ERROR, "Podano nieznany tryb ogloszenia!", sender);
                sender.sendMessage(ChatUtil.color(
                        "&fDostepne: &dchat, title, subtitle, actionbar"
                ));
                return;
            }
        }

        Logger.Out(Logger.LogType._SUCCESS, plugin.getMainConfig().getMessage("commands.broadcast.success"), sender);
    }
}
