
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

public class InvseeCmd extends CommandBase {
    private final Sgcore plugin;

    public InvseeCmd(Sgcore plugin) {
        super(
                "invsee",
                "Komenda do wyswietlania zawartosci ekwipunku gracza!",
                "/invsee <gracz>",
                "sgcore.mod",
                false,
                1, 1
        );

        this.plugin = plugin;
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if (!(sender instanceof Player)) {
            Logger.Out(
                    Logger.LogType._ERROR,
                    plugin.getMainConfig().getMessage("commands.gamemode.console"),
                    sender
            );
            return;
        }

        Player target = null;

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
        }

        player.openInventory(target.getInventory());
        Utils.playSound(player, Sound.ENTITY_PLAYER_LEVELUP);
    }
}
