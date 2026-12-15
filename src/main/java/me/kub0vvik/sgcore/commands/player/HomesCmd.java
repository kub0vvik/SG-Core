package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.HomeManager;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class HomesCmd extends CommandBase {

    private final Sgcore plugin;
    private final HomeManager manager;

    public HomesCmd(Sgcore plugin) {
        super(
                "homes",
                "Wyświetla listę domów",
                "/homes",
                "sgcore.homes",
                true,
                0,
                0
        );

        this.plugin = plugin;
        this.manager = HomeManager.get(plugin);
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {

        if (!(sender instanceof Player player)) {
            return;
        }

        Map<String, Location> homes = manager.getHomes(
                player.getUniqueId()
        );

        if (homes.isEmpty()) {
            player.sendMessage(plugin.getMainConfig().getMessage(
                    "commands.homes.empty"
            ));
            return;
        }

        int limit = manager.getHomeLimit(player);

        player.sendMessage(plugin.getMainConfig().getMessage(
                "commands.homes.list-header"
        ));

        for (Map.Entry<String, Location> entry : homes.entrySet()) {

            Location location = entry.getValue();

            player.sendMessage(
                    plugin.getMainConfig().getMessage(
                            "commands.homes.list-entry",
                            Map.of(
                                    "NAME", entry.getKey(),
                                    "X", String.valueOf(location.getBlockX()),
                                    "Y", String.valueOf(location.getBlockY()),
                                    "Z", String.valueOf(location.getBlockZ())
                            )
                    )
            );
        }

        player.sendMessage(
                plugin.getMainConfig().getMessage(
                        "commands.homes.list-footer",
                        Map.of(
                                "CURRENT", String.valueOf(homes.size()),
                                "LIMIT", limit == Integer.MAX_VALUE
                                        ? "∞"
                                        : String.valueOf(limit)
                        )
                )
        );
    }
}
