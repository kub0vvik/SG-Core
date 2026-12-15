package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.HomeManager;
import me.kub0vvik.sgcore.managers.TeleportManager;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class HomeCmd extends CommandBase {

    private final Sgcore plugin;
    private final HomeManager manager;

    public HomeCmd(Sgcore plugin) {
        super(
                "home",
                "Teleportuje do domu",
                "/home [nazwa]",
                "sgcore.home",
                true,
                0,
                1
        );

        this.plugin = plugin;
        this.manager = HomeManager.get(plugin);
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {

        if (!(sender instanceof Player player)) {
            return;
        }

        String name = args.length == 0 ? "home" : args[0];

        Location location = manager.getHome(
                player.getUniqueId(),
                name
        );

        if (location == null) {
            player.sendMessage(
                    plugin.getMainConfig().getMessage(
                            "commands.homes.not-found",
                            Map.of("NAME", name)
                    )
            );
            return;
        }

        boolean success = TeleportManager.get(plugin).teleport(
                player,
                location
        );

        if (!success) {
            player.sendMessage(plugin.getMainConfig().getMessage(
                    "commands.homes.already-teleporting"
            ));
        }
    }
}
