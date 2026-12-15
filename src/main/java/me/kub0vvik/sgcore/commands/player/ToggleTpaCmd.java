package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.UtilityManager;
import me.kub0vvik.sgcore.utils.handlers.UtilityCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class ToggleTpaCmd extends UtilityCommand {

    public ToggleTpaCmd(Sgcore plugin) {
        super(plugin, "toggletpa", "Włącza lub wyłącza otrzymywanie TPA",
                "/toggletpa <on/off>",
                "sgcore.toggletpa", 1, 1);
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        boolean enabled;

        if (args[0].equalsIgnoreCase("on")) {
            enabled = true;
        } else if (args[0].equalsIgnoreCase("off")) {
            enabled = false;
        } else {
            message(sender, "commands.toggletpa.usage");
            return;
        }

        UtilityManager manager = UtilityManager.get(plugin);
        manager.setTpaEnabled(player, enabled);

        message(sender, enabled
                ? "commands.toggletpa.enabled"
                : "commands.toggletpa.disabled");
    }
}
