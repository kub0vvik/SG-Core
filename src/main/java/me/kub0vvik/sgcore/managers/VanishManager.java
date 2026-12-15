package me.kub0vvik.sgcore.managers;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class VanishManager {

    private static VanishManager instance;

    private final Sgcore plugin;
    private final Set<UUID> vanished = new HashSet<>();

    private BukkitTask actionbarTask;

    private VanishManager(Sgcore plugin) {
        this.plugin = plugin;
        startActionbarTask();
    }

    public static VanishManager get(Sgcore plugin) {
        if (instance == null) {
            instance = new VanishManager(plugin);
        }

        return instance;
    }

    // ==========================================
    // VANISH STATUS
    // ==========================================

    public boolean isVanished(Player player) {
        return vanished.contains(player.getUniqueId());
    }

    public boolean isVanished(UUID uuid) {
        return vanished.contains(uuid);
    }

    public Set<UUID> getVanishedPlayers() {
        return Set.copyOf(vanished);
    }

    // ==========================================
    // ENABLE / DISABLE
    // ==========================================

    public void toggle(Player player) {
        if (isVanished(player)) {
            disable(player);
        } else {
            enable(player);
        }
    }

    public void enable(Player player) {
        UUID uuid = player.getUniqueId();

        if (vanished.contains(uuid)) return;

        vanished.add(uuid);

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.equals(player)) continue;

            if (canSeeVanished(online)) {
                online.showPlayer(plugin, player);
            } else {
                online.hidePlayer(plugin, player);
            }
        }

        player.sendMessage(
                plugin.getMainConfig().getMessage("commands.vanish.enabled")
        );
    }

    public void disable(Player player) {
        UUID uuid = player.getUniqueId();

        if (!vanished.remove(uuid)) return;

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.equals(player)) continue;

            online.showPlayer(plugin, player);
        }

        player.sendMessage(
                plugin.getMainConfig().getMessage("commands.vanish.disabled")
        );

        Utils.sendActionBar(player, "");
    }

    // ==========================================
    // VISIBILITY
    // ==========================================

    public boolean canSeeVanished(Player viewer) {
        return viewer.hasPermission("sgcore.vanish.see");
    }

    public void updateVisibility(Player viewer) {
        for (UUID uuid : vanished) {
            Player vanishedPlayer = Bukkit.getPlayer(uuid);

            if (vanishedPlayer == null) continue;
            if (viewer.equals(vanishedPlayer)) continue;

            if (canSeeVanished(viewer)) {
                viewer.showPlayer(plugin, vanishedPlayer);
            } else {
                viewer.hidePlayer(plugin, vanishedPlayer);
            }
        }
    }

    public boolean canSeePlayer(Player viewer, Player target) {
        if (!isVanished(target)) return true;

        return viewer.equals(target) || canSeeVanished(viewer);
    }

    // ==========================================
    // ACTIONBAR
    // ==========================================

    private void startActionbarTask() {
        actionbarTask = Bukkit.getScheduler().runTaskTimer(
                plugin,
                () -> {
                    String message = plugin.getMainConfig().getString(
                            "commands.vanish.actionbar"
                    );

                    if (message == null || message.isEmpty()) return;

                    for (UUID uuid : vanished) {
                        Player player = Bukkit.getPlayer(uuid);

                        if (player != null && player.isOnline()) {
                            Utils.sendActionBar(player, message);
                        }
                    }
                },
                0L,
                20L
        );
    }

    // ==========================================
    // CLEANUP
    // ==========================================

    public void handleJoin(Player player) {
        updateVisibility(player);
    }

    public void cleanup() {
        if (actionbarTask != null) {
            actionbarTask.cancel();
        }

        for (UUID uuid : new HashSet<>(vanished)) {
            Player player = Bukkit.getPlayer(uuid);

            if (player != null) {
                for (Player online : Bukkit.getOnlinePlayers()) {
                    if (!online.equals(player)) {
                        online.showPlayer(plugin, player);
                    }
                }
            }
        }

        vanished.clear();
    }
}
