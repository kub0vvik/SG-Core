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

public class TeleportAllCmd extends CommandBase {
    private final Sgcore plugin;
    private static Logger logger;

    public TeleportAllCmd(Sgcore plugin) {
        super(
                "tpall",
                "Teleportuje wszystkich graczy do siebie",
                "/tpall",
                "sgcore.tpall",
                false,
                0, 0
        );

        this.plugin = plugin;
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        int count = 0;

        for (Player target : Bukkit.getOnlinePlayers()) {
            if (target.equals(player)) continue;

            target.teleport(player.getLocation());
            Utils.playSound(target, Sound.ENTITY_PLAYER_LEVELUP);
            Utils.sendSubtitle(target, plugin.getMainConfig().getMessage("commands.tpall.broadcast"));
            count++;
        }

        Utils.playSound(player, Sound.ENTITY_PLAYER_LEVELUP);

        Logger.Out(
                Logger.LogType._SUCCESS,
                plugin.getMainConfig().getMessage("commands.tpall.success",
                        Map.of("AMOUNT", String.valueOf(count))),
                sender
        );
    }
}
