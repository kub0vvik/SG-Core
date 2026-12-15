
package me.kub0vvik.sgcore.commands.admin;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.utils.Utils;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class GodCmd extends CommandBase {
    private final Sgcore plugin;
    private static final Set<UUID> GOD_PLAYERS = new HashSet<>();
    private final String godModeOn;
    private final String godModeOff;

    public GodCmd(Sgcore plugin) {
        super(
                "god",
                "Komenda do wlaczania god",
                "/god [gracz]",
                "sgcore.mod",
                false,
                0, 1
        );

        this.plugin = plugin;

        godModeOn = plugin.getMainConfig().getMessage("commands.god.placeholders.god_enabled");
        godModeOff = plugin.getMainConfig().getMessage("commands.god.placeholders.god_disabled");
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {

        Player target;

        // /god nick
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
        } else {
            // /god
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

        UUID uuid = target.getUniqueId();
        boolean enabled;

        if (GOD_PLAYERS.contains(uuid)) {
            GOD_PLAYERS.remove(uuid);
            enabled = false;
        } else {
            GOD_PLAYERS.add(uuid);
            enabled = true;
        }

        Utils.playSound(target, Sound.ENTITY_PLAYER_LEVELUP);

        if(enabled) {
            Utils.sendSubtitle(target,
                    plugin.getMainConfig().getMessage(
                            "commands.god.subtitle",
                            Map.of("GOD_STATUS", godModeOn)
                    )
            );
        } else {
            Utils.sendSubtitle(target,
                    plugin.getMainConfig().getMessage(
                            "commands.god.subtitle",
                            Map.of("GOD_STATUS", godModeOff)
                    )
            );
        }
    }

    public static boolean isGod(Player player) {
        return GOD_PLAYERS.contains(player.getUniqueId());
    }
}
