package me.kub0vvik.sgcore.commands.admin;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.gui.SgcoreAdminGui;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.utils.Utils;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class TeleportHereCmd extends CommandBase {
    private final Sgcore plugin;
    private static Logger logger;

    public TeleportHereCmd(Sgcore plugin) {
        super(
                "tphere",
                "Teleportuje do gracza do siebie!",
                "/tphere <gracz>",
                "sgcore.tphere",
                false,
                1, 1
        );

        this.plugin = plugin;
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        Player target = Bukkit.getPlayerExact(args[0]);

        if (target == null) {
            Logger.Out(
                    Logger.LogType._ERROR,
                    plugin.getMainConfig().getMessage("commandHandler.player_not_found"),
                    sender
            );
            return;
        }

        target.teleport(player.getLocation());

        Utils.playSound(player, Sound.ENTITY_PLAYER_LEVELUP);
        Utils.playSound(target, Sound.ENTITY_PLAYER_LEVELUP);
        Utils.sendSubtitle(player, plugin.getMainConfig().getMessage("commands.tphere.success", Map.of("PLAYER", target.getName())));
        Utils.sendSubtitle(target, plugin.getMainConfig().getMessage("commands.tphere.target", Map.of("PLAYER", player.getName())));

    }
}
