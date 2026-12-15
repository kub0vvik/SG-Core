package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.UtilityManager;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.utils.Utils;
import me.kub0vvik.sgcore.utils.handlers.UtilityCommand;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;

import java.util.Map;

public class AnvilCmd extends UtilityCommand {

    public AnvilCmd(Sgcore plugin) {
        super(plugin, "anvil", "Otwiera kowadlo",
                "/anvil", "sgcore.anvil", 0, 0);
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

        player.openInventory(Bukkit.createInventory(player, InventoryType.ANVIL));

        Logger.Out(Logger.LogType._SUCCESS, plugin.getMainConfig().getMessage("commands.tools.anvil"), player);
    }
}

