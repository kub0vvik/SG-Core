
package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.utils.Utils;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class FeedCmd extends CommandBase {
    private final Sgcore plugin;

    public FeedCmd(Sgcore plugin) {
        super(
                "feed",
                "Uzupelnia punkty glodu!",
                "/feed [gracz]",
                "sgcore.player.feed",
                false,
                0, 1
        );

        this.plugin = plugin;
    }


    @Override
    public void onCommand(CommandSender sender, String[] args) {

        Player target;

        // /feed nick
        if (args.length == 1) {

            if (!sender.hasPermission("sgcore.mod")) {
                Logger.Out(
                        Logger.LogType._ERROR,
                        plugin.getMainConfig().getMessage("commandHandler.no_permission"),
                        sender
                );
                return;
            }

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
            // /feed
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

        String cooldownKey = "feed";

        if (args.length == 0) {
            if (Sgcore.cooldownManager.hasCooldown(target.getUniqueId(), cooldownKey)) {
                long remaining = Sgcore.cooldownManager.getRemaining(
                        target.getUniqueId(), cooldownKey
                );

                target.sendMessage("§cMusisz poczekać jeszcze " + remaining + " sekund!");
                return;
            }
        }

        target.setFoodLevel(20);
        target.setSaturation(20);

        Utils.playSound(target, Sound.ENTITY_PLAYER_LEVELUP);

        Utils.sendSubtitle(
                target,
                plugin.getMainConfig().getMessage("commands.feed.subtitle")
        );

        if (args.length == 0) {
            Sgcore.cooldownManager.setCooldown(
                    target.getUniqueId(), cooldownKey, 30
            );
        }
    }
}
