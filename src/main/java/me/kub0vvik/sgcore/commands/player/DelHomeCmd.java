package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.HomeManager;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.regex.Pattern;

public class DelHomeCmd extends CommandBase {

    private final Sgcore plugin;
    private final HomeManager manager;

    private static final Pattern NAME_PATTERN =
            Pattern.compile("[a-zA-Z0-9_-]{1,16}");

    public DelHomeCmd(Sgcore plugin) {
        super(
                "delhome",
                "Usuwa dom",
                "/delhome [nazwa]",
                "sgcore.home.delete",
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

        boolean deleted = manager.deleteHome(
                player.getUniqueId(),
                name
        );

        if (!deleted) {
            player.sendMessage(
                    plugin.getMainConfig().getMessage(
                            "commands.homes.not-found",
                            Map.of("NAME", name)
                    )
            );
            return;
        }

        player.sendMessage(
                plugin.getMainConfig().getMessage(
                        "commands.homes.deleted",
                        Map.of("NAME", name)
                )
        );
    }
}
