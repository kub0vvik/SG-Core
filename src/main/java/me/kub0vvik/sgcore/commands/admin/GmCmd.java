
package me.kub0vvik.sgcore.commands.admin;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.utils.Utils;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class GmCmd extends CommandBase {
    private final Sgcore plugin;

    public GmCmd(Sgcore plugin) {
        super(
                "gm",
                "Komenda do zmiany trybu gry!",
                "/gm <0/1/2/3> [gracz]",
                "sgcore.mod",
                false,
                1, 2
        );

        this.plugin = plugin;
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {

        Player target;

        // /gm 0 nick
        if (args.length == 2) {
            target = Bukkit.getPlayerExact(args[1]);

            if (target == null) {
                Logger.Out(
                        Logger.LogType._ERROR,
                        plugin.getMainConfig().getMessage("commandHandler.player_not_found"),
                        sender
                );
                return;
            }
        } else {
            // /gm 0
            if (!(sender instanceof Player)) {
                Logger.Out(
                        Logger.LogType._ERROR,
                        plugin.getMainConfig().getMessage("commands.gamemode.console"),
                        sender
                );
                return;
            }

            target = (Player) sender;
        }

        GameMode gameMode;
        String placeholder;

        switch (args[0].toLowerCase()) {
            case "0":
                gameMode = GameMode.SURVIVAL;
                placeholder = "survival";
                break;

            case "1":
                gameMode = GameMode.CREATIVE;
                placeholder = "creative";
                break;

            case "2":
                gameMode = GameMode.ADVENTURE;
                placeholder = "adventure";
                break;

            case "3":
                gameMode = GameMode.SPECTATOR;
                placeholder = "spectator";
                break;

            default:
                return;
        }

        target.setGameMode(gameMode);

        Utils.playSound(target, Sound.ENTITY_PLAYER_LEVELUP);

        Utils.sendSubtitle(
                target,
                plugin.getMainConfig().getMessage(
                        "commands.gamemode.subtitle",
                        Map.of(
                                "GAMEMODE",
                                plugin.getMainConfig().getMessage(
                                        "commands.gamemode.mode_placeholder." + placeholder
                                )
                        )
                )
        );
    }
}
