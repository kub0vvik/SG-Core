package me.kub0vvik.sgcore.commands.admin;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.TeleportManager;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.utils.Utils;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class SetSpawnCmd extends CommandBase {
    private final Sgcore plugin;
    private static Logger logger;

    public SetSpawnCmd(Sgcore plugin) {
        super(
                "setspawn",
                "Ustawia globalny spawn dla graczy",
                "/setspawn",
                "sgcore.setspawn",
                false,
                1, 1
        );

        this.plugin = plugin;
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        TeleportManager.get(plugin).setSpawn(
                player.getLocation()
        );

        Utils.playSound(player, Sound.ENTITY_PLAYER_LEVELUP);
        Utils.sendSubtitle(player, plugin.getMainConfig().getMessage("commands.spawn.set"));
    }
}
