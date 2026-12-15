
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

public class TimeCmd extends CommandBase {
    private final Sgcore plugin;

    public TimeCmd(Sgcore plugin) {
        super(
                "time",
                "Komenda do zmiany czasu na serwerze!",
                "/time <day/night>",
                "sgcore.mod",
                false,
                1, 1
        );

        this.plugin = plugin;
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        String timeType;
        long time;

        switch (args[0].toLowerCase()) {
            case "day":
                timeType = "time_day";
                time = 1000;
                break;

            case "night":
                timeType = "time_night";
                time = 13000;
                break;

            default:
                return;
        }


        Utils.playSound(player, Sound.ENTITY_PLAYER_LEVELUP);
        player.getWorld().setTime(time);

        Utils.sendSubtitle(
                player,
                plugin.getMainConfig().getMessage(
                        "commands.time.subtitle",
                        Map.of(
                                "TIME",
                                plugin.getMainConfig().getMessage(
                                        "commands.time.time_type." + timeType
                                )
                        )
                )
        );
    }
}
