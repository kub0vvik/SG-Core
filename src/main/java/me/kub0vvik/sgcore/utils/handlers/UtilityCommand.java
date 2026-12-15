package me.kub0vvik.sgcore.utils.handlers;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.VanishManager;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public abstract class UtilityCommand extends CommandBase {

    protected final Sgcore plugin;

    public UtilityCommand(
            Sgcore plugin,
            String name,
            String description,
            String usage,
            String permission,
            int minArgs,
            int maxArgs,
            String... aliases
    ) {
        super(name, description, usage, permission, true,
                minArgs, maxArgs, aliases);

        this.plugin = plugin;
    }

    protected Player getPlayer(String name, Player viewer) {
        Player target = Bukkit.getPlayerExact(name);

        if (target == null) return null;

        VanishManager manager = VanishManager.get(plugin);

        if (!manager.canSeePlayer(viewer, target)) {
            return null;
        }

        return target;
    }

    protected void message(CommandSender sender, String path) {
        sender.sendMessage(plugin.getMainConfig().getMessage(path));
    }

    protected void message(
            CommandSender sender,
            String path,
            Map<String, String> placeholders
    ) {
        sender.sendMessage(
                plugin.getMainConfig().getMessage(path, placeholders)
        );
    }

    protected void usage(CommandSender sender) {
        message(sender, "commands.general.usage");
    }

    protected void playerNotFound(CommandSender sender) {
        message(sender, "commandHandler.player_not_found");
    }

    private boolean senderCanSeeVanished() {
        return false;
    }
}
