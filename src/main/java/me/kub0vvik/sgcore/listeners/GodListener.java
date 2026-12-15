package me.kub0vvik.sgcore.listeners;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.commands.admin.GodCmd;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public class GodListener implements Listener {

    private final Sgcore plugin;

    public GodListener(Sgcore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (GodCmd.isGod(player)) {
            event.setCancelled(true);
        }
    }
}
