package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.UtilityManager;
import me.kub0vvik.sgcore.utils.handlers.UtilityCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class TpaCmd extends UtilityCommand {

    public TpaCmd(Sgcore plugin) {
        super(plugin, "tpa", "Wysyła prośbę o teleportację",
                "/tpa <gracz>", "sgcore.tpa", 1, 1);
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        Player target = getPlayer(args[0], player);

        if (target == null) {
            playerNotFound(sender);
            return;
        }

        UtilityManager manager = UtilityManager.get(plugin);

        UtilityManager.TpaResult result =
                manager.createRequest(player, target);

        switch (result) {
            case SUCCESS -> {
                message(player, "commands.tpa.sent",
                        Map.of("PLAYER", target.getName()));

                message(target, "commands.tpa.received",
                        Map.of("PLAYER", player.getName()));
            }

            case SELF -> message(sender, "commands.general.self");

            case COOLDOWN -> message(sender, "commands.tpa.cooldown");

            case ALREADY_ACTIVE ->
                    message(sender, "commands.tpa.already-active");

            case DISABLED ->
                    message(sender, "commands.tpa.disabled");

            case OFFLINE ->
                    message(sender, "commands.general.player-offline");

            default -> message(sender, "commands.tpa.error");
        }
    }
}
