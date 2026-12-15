
package me.kub0vvik.sgcore.commands.admin;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.utils.PlayerNetworkUtil;
import me.kub0vvik.sgcore.utils.Utils;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

public class PingCmd extends CommandBase {
    private final Sgcore plugin;

    public PingCmd(Sgcore plugin) {
        super(
                "ping",
                "Komenda do sprawdzania informacji o graczu!",
                "/ping <gracz>",
                "sgcore.ping",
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

        String ip = PlayerNetworkUtil.getIp(target);
        int port = PlayerNetworkUtil.getPort(target);
        int ping = PlayerNetworkUtil.getPing(target);

        List<String> message = plugin.getMainConfig().getStringList(
                "commands.ping.success"
        );

        Utils.sendMessage(player, message, Map.of(
                "IP", String.valueOf(ip),
                "PORT", String.valueOf(port),
                "PING", String.valueOf(ping),
                "PLAYER", target.getDisplayName()
        ));

        Utils.playSound(player, Sound.ENTITY_PLAYER_LEVELUP);
    }
}
