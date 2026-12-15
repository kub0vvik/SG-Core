
package me.kub0vvik.sgcore.listeners;

import me.kub0vvik.sgcore.Sgcore;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.List;
import java.util.Locale;

public class CombatLogListener implements Listener {

    private final Sgcore plugin;

    public CombatLogListener(Sgcore plugin) {
        this.plugin = plugin;
    }

    // Wykrywanie PvP
    @EventHandler(ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
        if (!isCombatLogEnabled()) {
            return;
        }

        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }

        Player attacker = getAttacker(event.getDamager());

        if (attacker == null || attacker.equals(victim)) {
            return;
        }

        plugin.getCombatLogManager().tag(victim);
        plugin.getCombatLogManager().tag(attacker);
    }

    // Blokowanie teleportacji
    @EventHandler(ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        if (!isCombatLogEnabled()) {
            return;
        }

        Player player = event.getPlayer();

        if (!plugin.getCombatLogManager().isInCombat(player)) {
            return;
        }

        event.setCancelled(true);

        player.sendMessage(
                plugin.getMainConfig().getMessage(
                        "combatlog.messages.teleport-blocked"
                )
        );
    }

    // Blokowanie komend
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        if (!isCombatLogEnabled()) {
            return;
        }

        Player player = event.getPlayer();

        if (!plugin.getCombatLogManager().isInCombat(player)) {
            return;
        }

        List<String> blockedCommands = plugin.getMainConfig()
                .getConfig()
                .getStringList("combatlog.blocked-commands");

        String command = event.getMessage()
                .substring(1)
                .split(" ")[0]
                .toLowerCase(Locale.ROOT);

        // Obsługa komend z namespace, np. essentials:home
        if (command.contains(":")) {
            command = command.substring(command.indexOf(':') + 1);
        }

        for (String blocked : blockedCommands) {
            String normalized = blocked.toLowerCase(Locale.ROOT);

            if (normalized.startsWith("/")) {
                normalized = normalized.substring(1);
            }

            if (command.equals(normalized)) {
                event.setCancelled(true);

                player.sendMessage(
                        plugin.getMainConfig().getMessage(
                                "combatlog.messages.command-blocked"
                        )
                );

                return;
            }
        }
    }

    // Kara za wylogowanie
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (!isCombatLogEnabled()) {
            return;
        }

        plugin.getCombatLogManager().handleQuit(event.getPlayer());
    }

    // Kara po ponownym wejściu
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!isCombatLogEnabled()) {
            return;
        }

        plugin.getCombatLogManager().handleJoin(event.getPlayer());
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        // Usuwanie CombatLoga martwego gracza
        plugin.getCombatLogManager().remove(victim);

        // Usuwanie CombatLoga zabójcy
        if (killer != null) {
            plugin.getCombatLogManager().remove(killer);
        }
    }

    // Pobieranie atakującego, również z pocisków
    private Player getAttacker(Entity entity) {

        if (entity instanceof Player player) {
            return player;
        }

        if (entity instanceof Projectile projectile
                && projectile.getShooter() instanceof Player player) {
            return player;
        }

        return null;
    }

    private boolean isCombatLogEnabled() {
        return plugin.getMainConfig()
                .getConfig()
                .getBoolean("combatlog.enabled", true);
    }
}
