
package me.kub0vvik.sgcore.commands.admin;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.gui.SgcoreAdminGui;
import me.kub0vvik.sgcore.utils.Logger;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SgcoreCmd extends CommandBase {

    private final Sgcore plugin;
    private final SgcoreAdminGui adminGUI;
    private static Logger logger;

    public SgcoreCmd(Sgcore plugin) {
        super(
                "sgcore",
                "Komenda do zarzadzania pluginem",
                "/sgcore",
                "sgcore.root",
                false,
                0, 0
        );

        this.plugin = plugin;
        this.adminGUI = new SgcoreAdminGui(plugin);
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {

        if (!(sender instanceof Player player)) {
            Logger.Out(Logger.LogType._ERROR, plugin.getMainConfig().getMessage("commands.sgcore.messages.console"), sender);
            return;
        }

        adminGUI.open(player);
    }
}
