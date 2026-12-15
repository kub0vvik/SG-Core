package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.TeleportManager;
import me.kub0vvik.sgcore.utils.handlers.UtilityCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SpawnCmd extends UtilityCommand {

    public SpawnCmd(Sgcore plugin) {
        super(plugin, "spawn", "Teleportuje na spawn",
                "/spawn", "sgcore.spawn", 0, 0);
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        TeleportManager manager = TeleportManager.get(plugin);

        if (manager.getSpawn() == null) {
            message(sender, "commands.spawn.not-set");
            return;
        }

        if (manager.isTeleporting(player)) {
            message(sender, "commands.spawn.already-teleporting");
            return;
        }

        if (manager.teleport(player, manager.getSpawn())) {
            message(sender, "commands.spawn.started");
        }
    }
}
