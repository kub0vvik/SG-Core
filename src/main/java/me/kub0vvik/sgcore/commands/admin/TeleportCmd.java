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

public class TeleportCmd extends CommandBase {
    private final Sgcore plugin;
    private static Logger logger;

    public TeleportCmd(Sgcore plugin) {
        super(
                "tp",
                "Teleportuje do gracza",
                "/tp <gracz>",
                "sgcore.tp",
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

        player.teleport(target.getLocation());
        Utils.playSound(player, Sound.ENTITY_PLAYER_LEVELUP);
        Utils.sendSubtitle(player, plugin.getMainConfig().getMessage("commands.tp.success", Map.of("PLAYER", target.getName())));
    }
}
