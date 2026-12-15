package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.UtilityManager;
import me.kub0vvik.sgcore.utils.handlers.UtilityCommand;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class IgnoreListCmd extends UtilityCommand {

    public IgnoreListCmd(Sgcore plugin) {
        super(plugin, "ignorelist", "Lista ignorowanych graczy",
                "/ignorelist", "sgcore.ignorelist", 0, 0);
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        message(sender, "commands.ignorelist.header");

        for (var uuid : UtilityManager.get(plugin).getIgnored(player)) {
            String name = Bukkit.getOfflinePlayer(uuid).getName();

            if (name == null) name = uuid.toString();

            message(sender, "commands.ignorelist.entry",
                    java.util.Map.of("PLAYER", name));
        }

        message(sender, "commands.ignorelist.footer");
    }
}
