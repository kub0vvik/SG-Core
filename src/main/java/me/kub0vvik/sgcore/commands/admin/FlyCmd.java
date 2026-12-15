
package me.kub0vvik.sgcore.commands.admin;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.utils.Utils;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class FlyCmd extends CommandBase {
    private final Sgcore plugin;
    private final String flyOn;
    private final String flyOff;

    public FlyCmd(Sgcore plugin) {
        super(
                "fly",
                "Komenda do wlaczania latania!",
                "/fly [gracz]",
                "sgcore.mod",
                false,
                0, 1
        );

        this.plugin = plugin;

        flyOn = plugin.getMainConfig().getMessage("commands.fly.placeholders.fly_enabled");
        flyOff = plugin.getMainConfig().getMessage("commands.fly.placeholders.fly_disabled");
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {

        Player target;

        // /fly nick
        if (args.length == 1) {
            target = Bukkit.getPlayerExact(args[0]);

            if (target == null) {
                Logger.Out(
                        Logger.LogType._ERROR,
                        plugin.getMainConfig().getMessage("commandHandler.player_not_found"),
                        sender
                );
                return;
            }

        } else {
            // /fly
            if (!(sender instanceof Player)) {
                Logger.Out(
                        Logger.LogType._ERROR,
                        plugin.getMainConfig().getMessage("commandHandler.only_player"),
                        sender
                );
                return;
            }

            target = (Player) sender;
        }

        boolean enabled = !target.getAllowFlight();

        target.setAllowFlight(enabled);

        Utils.playSound(target, Sound.ENTITY_PLAYER_LEVELUP);

        if(enabled) {
            Utils.sendSubtitle(target,
                    plugin.getMainConfig().getMessage(
                            "commands.fly.subtitle",
                            Map.of("FLY_STATUS", flyOn)
                    )
            );
        } else {
            Utils.sendSubtitle(target,
                    plugin.getMainConfig().getMessage(
                            "commands.fly.subtitle",
                            Map.of("FLY_STATUS", flyOff)
                    )
            );
        }
    }
}
