package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.UtilityManager;
import me.kub0vvik.sgcore.utils.handlers.UtilityCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class MsgCmd extends UtilityCommand {

    public MsgCmd(Sgcore plugin) {
        super(plugin, "msg", "Wysyła prywatną wiadomość",
                "/msg <gracz> <wiadomość>",
                "sgcore.msg", 2, Integer.MAX_VALUE, "tell", "w");
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        Player target = getPlayer(args[0], player);

        if (target == null) {
            playerNotFound(sender);
            return;
        }

        if (player.equals(target)) {
            message(sender, "commands.general.self");
            return;
        }

        UtilityManager manager = UtilityManager.get(plugin);

        if (manager.isIgnoring(target, player)) {
            message(sender, "commands.msg.ignored-by-target");
            return;
        }

        String content = String.join(" ",
                java.util.Arrays.copyOfRange(args, 1, args.length));

        Map<String, String> placeholders = Map.of(
                "PLAYER", target.getName(),
                "MESSAGE", content
        );

        message(player, "commands.msg.sender", placeholders);

        message(target, "commands.msg.receiver", Map.of(
                "PLAYER", player.getName(),
                "MESSAGE", content
        ));

        manager.setLastMessage(player, target);
    }
}
