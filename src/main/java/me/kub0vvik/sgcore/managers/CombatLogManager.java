
package me.kub0vvik.sgcore.managers;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class CombatLogManager {

    private final Sgcore plugin;

    private final Map<UUID, Long> combatPlayers = new HashMap<>();
    private final Set<UUID> pendingDeath = new HashSet<>();

    private BukkitTask combatTask;

    public CombatLogManager(Sgcore plugin) {
        this.plugin = plugin;
        startTask();
    }

    // Rozpoczęcie lub odnowienie combat
    public void tag(Player player) {
        UUID uuid = player.getUniqueId();

        boolean alreadyInCombat = isInCombat(player);

        int combatTime = plugin.getMainConfig()
                .getConfig()
                .getInt("combatlog.time", 30);

        combatPlayers.put(
                uuid,
                System.currentTimeMillis() + (combatTime * 1000L)
        );

        if (!alreadyInCombat) {
            sendMessage(player, "combatlog.messages.combat-start");
        }
    }

    // Sprawdzanie combat
    public boolean isInCombat(Player player) {
        Long expireTime = combatPlayers.get(player.getUniqueId());

        if (expireTime == null) {
            return false;
        }

        return System.currentTimeMillis() < expireTime;
    }

    // Pozostały czas
    public long getRemainingTime(Player player) {
        Long expireTime = combatPlayers.get(player.getUniqueId());

        if (expireTime == null) {
            return 0;
        }

        return Math.max(
                0,
                (expireTime - System.currentTimeMillis() + 999) / 1000
        );
    }

    // Usuwanie combat
    public void remove(Player player) {
        combatPlayers.remove(player.getUniqueId());

        if (player.isOnline() && !player.isDead()) {
            Utils.sendActionBar(player,"combatlog.messages.combat-end");
        }
    }

    // Automatyczne odliczanie
    private void startTask() {
        combatTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {

            Iterator<Map.Entry<UUID, Long>> iterator =
                    combatPlayers.entrySet().iterator();

            while (iterator.hasNext()) {
                Map.Entry<UUID, Long> entry = iterator.next();

                UUID uuid = entry.getKey();
                long expireTime = entry.getValue();

                Player player = Bukkit.getPlayer(uuid);

                if (player == null) {
                    iterator.remove();
                    continue;
                }

                long remaining = Math.max(
                        0,
                        (expireTime - System.currentTimeMillis() + 999) / 1000
                );

                if (remaining <= 0) {
                    iterator.remove();
                    sendMessage(player, "combatlog.messages.combat-end");
                    continue;
                }

                if (plugin.getMainConfig().getConfig()
                        .getBoolean("combatlog.actionbar.enabled", true)) {

                    sendActionBar(player, remaining);
                }
            }

        }, 20L, 20L);
    }

    // ActionBar
    private void sendActionBar(Player player, long time) {
        String message = plugin.getMainConfig().getMessage(
                "combatlog.actionbar.message",
                Map.of("TIME", String.valueOf(time))
        );

        player.spigot().sendMessage(
                net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                net.md_5.bungee.api.chat.TextComponent.fromLegacyText(message)
        );
    }

    // Obsługa wylogowania
    public void handleQuit(Player player) {
        UUID uuid = player.getUniqueId();

        if (!isInCombat(player)) {
            remove(player);
            return;
        }

        String punishment = plugin.getMainConfig()
                .getConfig()
                .getString("combatlog.punishment", "DEATH");

        if ("CLEAR_INVENTORY".equalsIgnoreCase(punishment)) {
            player.getInventory().clear();
            player.getInventory().setArmorContents(null);
            player.getInventory().setItemInOffHand(null);

        } else if ("DEATH".equalsIgnoreCase(punishment)) {
            pendingDeath.add(uuid);
        }

        sendMessage(player, "combatlog.messages.combat-quit");
        remove(player);
    }

    // Kara po ponownym wejściu
    public void handleJoin(Player player) {
        UUID uuid = player.getUniqueId();

        if (!pendingDeath.remove(uuid)) {
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline() && !player.isDead()) {
                player.setHealth(0.0);
            }
        });
    }

    // Wiadomości z configu
    private void sendMessage(Player player, String path) {
        String message = plugin.getMainConfig().getMessage(path);

        player.sendMessage(message);
    }

    public void clearAll() {
        combatPlayers.clear();
    }

    // Zatrzymanie managera
    public void shutdown() {
        if (combatTask != null) {
            combatTask.cancel();
        }

        combatPlayers.clear();
    }
}
