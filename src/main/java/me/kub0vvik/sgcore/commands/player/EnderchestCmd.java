package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.utils.Utils;
import me.kub0vvik.sgcore.utils.handlers.UtilityCommand;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;

import java.util.Map;

public class EnderchestCmd extends UtilityCommand {

    public EnderchestCmd(Sgcore plugin) {
        super(plugin, "ec", "Otwiera enderchesta",
                "/ec", "sgcore.enderchest", 0, 0);
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            Logger.Out(
                    Logger.LogType._ERROR,
                    plugin.getMainConfig().getMessage("commandHandler.only_player"),
                    sender
            );
            return;
        }

        Player player = (Player) sender;
        Utils.playSound(player, Sound.ENTITY_PLAYER_LEVELUP);

        player.openInventory(Bukkit.createInventory(player, InventoryType.ENDER_CHEST));

        Logger.Out(Logger.LogType._SUCCESS, plugin.getMainConfig().getMessage("commands.tools.enderchest"), player);
    }
}

