package me.kub0vvik.sgcore.commands.player;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.kits.KitGUI;
import me.kub0vvik.sgcore.utils.handlers.CommandBase;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class KitsCmd extends CommandBase {
    private final KitGUI gui;
    public KitsCmd(Sgcore plugin) {
        super("kits", "Otwiera menu zestawów", "/kits", "", true, 0, 0, "kit");
        this.gui = plugin.getKitGUI();
    }
    @Override public void onCommand(CommandSender sender, String[] args) { gui.open((Player) sender); }
}
