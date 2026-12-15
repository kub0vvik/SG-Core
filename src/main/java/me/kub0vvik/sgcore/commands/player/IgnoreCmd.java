package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.UtilityManager;
import me.kub0vvik.sgcore.utils.handlers.UtilityCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class IgnoreCmd extends UtilityCommand {

    public IgnoreCmd(Sgcore plugin) {
        super(plugin, "ignore", "Ignoruje gracza",
                "/ignore <gracz>",
                "sgcore.ignore", 1, 1);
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

        boolean removed = UtilityManager.get(plugin)
                .toggleIgnore(player, target);

        message(sender, removed
                        ? "commands.ignore.removed"
                        : "commands.ignore.added",
                Map.of("PLAYER", target.getName()));
    }
}
