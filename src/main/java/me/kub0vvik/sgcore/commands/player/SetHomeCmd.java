package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.HomeManager;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.regex.Pattern;

public class SetHomeCmd extends CommandBase {

    private final Sgcore plugin;
    private final HomeManager manager;

    private static final Pattern NAME_PATTERN =
            Pattern.compile("[a-zA-Z0-9_-]{1,16}");

    public SetHomeCmd(Sgcore plugin) {
        super(
                "sethome",
                "Ustawia dom",
                "/sethome [nazwa]",
                "sgcore.home.set",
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

        if (!NAME_PATTERN.matcher(name).matches()) {
            player.sendMessage(plugin.getMainConfig().getMessage(
                    "commands.homes.invalid-name"
            ));
            return;
        }

        int limit = manager.getHomeLimit(player);
        int current = manager.getHomeCount(player.getUniqueId());

        boolean exists = manager.hasHome(
                player.getUniqueId(),
                name
        );

        if (!exists && current >= limit) {
            player.sendMessage(
                    plugin.getMainConfig().getMessage(
                            "commands.homes.limit",
                            Map.of(
                                    "LIMIT",
                                    limit == Integer.MAX_VALUE
                                            ? "∞"
                                            : String.valueOf(limit)
                            )
                    )
            );
            return;
        }

        boolean saved = manager.setHome(
                player.getUniqueId(),
                name,
                player.getLocation()
        );

        if (!saved) {
            player.sendMessage(plugin.getMainConfig().getMessage(
                    "commands.homes.save-error"
            ));
            return;
        }

        player.sendMessage(
                plugin.getMainConfig().getMessage(
                        "commands.homes.set",
                        Map.of("NAME", name)
                )
        );
    }
}
