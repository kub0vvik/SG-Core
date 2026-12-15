package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.UtilityManager;
import me.kub0vvik.sgcore.utils.handlers.UtilityCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class TpAcceptCmd extends UtilityCommand {

    public TpAcceptCmd(Sgcore plugin) {
        super(plugin, "tpaccept", "Akceptuje prośbę TPA",
                "/tpaccept", "sgcore.tpaccept", 0, 0);
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        UtilityManager manager = UtilityManager.get(plugin);

        Player requester = manager.getRequester(player);

        UtilityManager.TpaResult result =
                manager.acceptRequest(player);

        switch (result) {
            case SUCCESS -> {
                message(player, "commands.tpaccept.success");

                if (requester != null) {
                    message(requester, "commands.tpaccept.target",
                            Map.of("PLAYER", player.getName()));
                }
            }

            case NO_REQUEST ->
                    message(sender, "commands.tpa.no-request");

            case OFFLINE ->
                    message(sender, "commands.general.player-offline");

            default -> message(sender, "commands.tpa.error");
        }
    }
}
