package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.UtilityManager;
import me.kub0vvik.sgcore.utils.handlers.UtilityCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class ReplyCmd extends UtilityCommand {

    public ReplyCmd(Sgcore plugin) {
        super(plugin, "reply", "Odpowiada na ostatnią wiadomość",
                "/reply <wiadomość>",
                "sgcore.reply", 1, Integer.MAX_VALUE, "r", "re");
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        UtilityManager manager = UtilityManager.get(plugin);
        Player target = manager.getLastMessage(player);

        if (target == null) {
            message(sender, "commands.msg.no-reply");
            return;
        }

        if (!target.isOnline()) {
            message(sender, "commands.general.player-offline");
            return;
        }

        if (manager.isIgnoring(target, player)) {
            message(sender, "commands.msg.ignored-by-target");
            return;
        }

        String content = String.join(" ", args);

        message(player, "commands.msg.sender", Map.of(
                "PLAYER", target.getName(),
                "MESSAGE", content
        ));

        message(target, "commands.msg.receiver", Map.of(
                "PLAYER", player.getName(),
                "MESSAGE", content
        ));

        manager.setLastMessage(player, target);
    }
}
