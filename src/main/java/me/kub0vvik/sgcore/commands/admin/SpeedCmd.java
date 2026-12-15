
package me.kub0vvik.sgcore.commands.admin;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.utils.Utils;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SpeedCmd extends CommandBase {
    private final Sgcore plugin;

    public SpeedCmd(Sgcore plugin) {
        super(
                "speed",
                "Komenda do zmiany predkosci!",
                "/speed <poziom>",
                "sgcore.mod",
                false,
                1, 1
        );

        this.plugin = plugin;
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        double speedLevel = 0;

        if (!(sender instanceof Player)) {
            Logger.Out(
                    Logger.LogType._ERROR,
                    plugin.getMainConfig().getMessage("commands.gamemode.console"),
                    sender
            );
            return;
        }

        try {
            speedLevel = Double.valueOf(args[0]);
        } catch (Exception e) {
            Logger.Out(Logger.LogType._ERROR, plugin.getMainConfig().getMessage("commands.speed.error"), sender);

        }

        Utils.playSound(player, Sound.ENTITY_PLAYER_LEVELUP);

        setPlayerSpeed(player, speedLevel);
    }

    private void setPlayerSpeed(Player player, double a) {
        if (a > 10) {

            Logger.Out(Logger.LogType._ERROR, plugin.getMainConfig().getMessage("commands.speed.error_level_to_high"), player);

            return;
        }

        a = a * 0.1;

        if (player.isFlying()) {
            player.setFlySpeed((float) a);
            Utils.sendSubtitle(player, plugin.getMainConfig().getMessage("commands.speed.success"));
        } else {
            player.setWalkSpeed((float) a);
            Utils.sendSubtitle(player, plugin.getMainConfig().getMessage("commands.speed.success"));
        }
    }
}
