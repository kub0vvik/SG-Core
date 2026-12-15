package me.kub0vvik.sgcore.commands.admin;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.gui.SgcoreAdminGui;
import me.kub0vvik.sgcore.managers.VanishManager;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.utils.Utils;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class VanishCmd extends CommandBase {
    private final Sgcore plugin;
    private static Logger logger;

    public VanishCmd(Sgcore plugin) {
        super(
                "vanish",
                "Znikasz...",
                "/vanish",
                "sgcore.vanish",
                false,
                0, 0, "v"
        );

        this.plugin = plugin;
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        Utils.playSound(player, Sound.ENTITY_PLAYER_LEVELUP);

        VanishManager.get(plugin).toggle(player);
    }
}
