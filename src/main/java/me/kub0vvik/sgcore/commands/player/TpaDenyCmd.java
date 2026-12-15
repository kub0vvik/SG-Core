package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.UtilityManager;
import me.kub0vvik.sgcore.utils.handlers.UtilityCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class TpaDenyCmd extends UtilityCommand {

    public TpaDenyCmd(Sgcore plugin) {
        super(plugin, "tpadeny", "Odrzuca prośbę TPA",
                "/tpadeny", "sgcore.tpadeny", 0, 0);
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        UtilityManager manager = UtilityManager.get(plugin);
        Player requester = manager.getRequester(player);

        UtilityManager.TpaResult result =
                manager.denyRequest(player);

        if (result == UtilityManager.TpaResult.NO_REQUEST) {
            message(sender, "commands.tpa.no-request");
            return;
        }

        message(player, "commands.tpadeny.success");

        if (requester != null) {
            message(requester, "commands.tpadeny.target",
                    Map.of("PLAYER", player.getName()));
        }
    }
}

