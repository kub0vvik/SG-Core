
package me.kub0vvik.sgcore.listeners;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.managers.VanishManager;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.TabCompleteEvent;

import java.util.ArrayList;

public class VanishListener implements Listener {

    private final Sgcore plugin;
    private final VanishManager manager;

    public VanishListener(Sgcore plugin) {
        this.plugin = plugin;
        this.manager = VanishManager.get(plugin);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if (manager.isVanished(player)) {
            event.setJoinMessage(null);
        }

        Bukkit.getScheduler().runTask(
                plugin,
                () -> manager.handleJoin(player)
        );
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onQuit(PlayerQuitEvent event) {
        if (manager.isVanished(event.getPlayer())) {
            event.setQuitMessage(null);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player
                && manager.isVanished(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onTabComplete(TabCompleteEvent event) {
        if (!(event.getSender() instanceof Player viewer)) return;

        if (manager.canSeeVanished(viewer)) return;

        event.setCompletions(
                new ArrayList<>(event.getCompletions()).stream()
                        .filter(name -> {
                            Player target = Bukkit.getPlayerExact(name);

                            return target == null
                                    || !manager.isVanished(target);
                        })
                        .toList()
        );
    }
}
