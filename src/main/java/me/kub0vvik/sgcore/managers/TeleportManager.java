
package me.kub0vvik.sgcore.managers;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.ChatUtil;
import me.kub0vvik.sgcore.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeleportManager {

    private static TeleportManager instance;

    private final Sgcore plugin;
    private final Map<UUID, TeleportData> pending = new HashMap<>();

    private static class TeleportData {
        private final Location startLocation;
        private final Location destination;
        private final PotionEffect oldBlindness;
        private final PotionEffect oldNausea;
        private BukkitTask task;
        private int remaining;

        private TeleportData(
                Location startLocation,
                Location destination,
                PotionEffect oldBlindness,
                PotionEffect oldNausea,
                int remaining
        ) {
            this.startLocation = startLocation.clone();
            this.destination = destination.clone();
            this.oldBlindness = oldBlindness;
            this.oldNausea = oldNausea;
            this.remaining = remaining;
        }
    }

    private TeleportManager(Sgcore plugin) {
        this.plugin = plugin;
    }

    public static TeleportManager get(Sgcore plugin) {
        if (instance == null) {
            instance = new TeleportManager(plugin);
        }
        return instance;
    }

    public boolean isTeleporting(Player player) {
        return pending.containsKey(player.getUniqueId());
    }

    public boolean teleport(Player player, Location destination) {
        if (destination == null || destination.getWorld() == null) {
            return false;
        }

        UUID uuid = player.getUniqueId();

        // Nie pozwalamy uruchomić kilku teleportacji jednocześnie
        if (pending.containsKey(uuid)) {
            return false;
        }

        boolean enabled = plugin.getMainConfig().getBoolean(
                "teleport.delay.enabled"
        );

        int seconds = Math.max(0, plugin.getMainConfig().getInt("teleport.delay.seconds"));

        if (!enabled || seconds <= 0) {
            player.teleport(destination);
            sendActionbar(player, "teleport.delay.actionbar.success");
            return true;
        }

        PotionEffect oldBlindness =
                player.getPotionEffect(PotionEffectType.BLINDNESS);

        PotionEffect oldNausea =
                player.getPotionEffect(PotionEffectType.NAUSEA);

        TeleportData data = new TeleportData(
                player.getLocation(),
                destination,
                oldBlindness,
                oldNausea,
                seconds
        );

        pending.put(uuid, data);

        applyEffects(player);

        updateActionbar(player, seconds);

        data.task = Bukkit.getScheduler().runTaskTimer(
                plugin,
                () -> {
                    if (!player.isOnline()) {
                        cancel(player, false);
                        return;
                    }

                    TeleportData current = pending.get(uuid);

                    if (current != data) {
                        return;
                    }

                    current.remaining--;

                    if (current.remaining <= 0) {
                        finish(player);
                        return;
                    }

                    updateActionbar(player, current.remaining);
                },
                20L,
                20L
        );

        return true;
    }

    private void finish(Player player) {
        UUID uuid = player.getUniqueId();

        TeleportData data = pending.remove(uuid);

        if (data == null) return;

        if (data.task != null) {
            data.task.cancel();
        }

        removeEffects(player, data);

        player.teleport(data.destination);

        sendActionbar(player, "teleport.delay.actionbar.success");
    }

    public void cancel(Player player) {
        cancel(player, true);
    }

    private void cancel(Player player, boolean notify) {
        UUID uuid = player.getUniqueId();

        TeleportData data = pending.remove(uuid);

        if (data == null) return;

        if (data.task != null) {
            data.task.cancel();
        }

        if (player.isOnline()) {
            removeEffects(player, data);

            if (notify) {
                sendActionbar(
                        player,
                        "teleport.delay.actionbar.cancelled"
                );
            } else {
                clearActionbar(player);
            }
        }
    }

    private void applyEffects(Player player) {
        int duration = Math.max(1,
                plugin.getMainConfig().getInt("teleport.delay.seconds") + 2
        ) * 20;

        if ( plugin.getMainConfig().getBoolean(
                "teleport.delay.effects.blindness"
        )) {
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.BLINDNESS,
                    duration,
                    0,
                    false,
                    false,
                    false
            ));
        }

        if (plugin.getMainConfig().getBoolean(
                "teleport.delay.effects.nausea"
        )) {
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.NAUSEA,
                    duration,
                    0,
                    false,
                    false,
                    false
            ));
        }
    }

    private void removeEffects(Player player, TeleportData data) {
        player.removePotionEffect(PotionEffectType.BLINDNESS);
        player.removePotionEffect(PotionEffectType.NAUSEA);

        if (data.oldBlindness != null) {
            player.addPotionEffect(data.oldBlindness);
        }

        if (data.oldNausea != null) {
            player.addPotionEffect(data.oldNausea);
        }
    }

    private void updateActionbar(Player player, int seconds) {
        if (!plugin.getMainConfig().getBoolean(
                "teleport.delay.actionbar.enabled"
        )) {
            return;
        }

        String message =  plugin.getMainConfig().getMessage(
                "teleport.delay.actionbar.message", Map.of("TIME", String.valueOf(seconds))
        );

        Utils.sendActionBar(player, message);
    }

    private void sendActionbar(Player player, String path) {
        if (!plugin.getMainConfig().getBoolean(
                "teleport.delay.actionbar.enabled"
        )) {
            return;
        }

        String message = plugin.getConfig().getString(path);

        if (message == null || message.isEmpty()) return;

        Utils.sendActionBar(player, message);
    }

    private void clearActionbar(Player player) {
        Utils.sendActionBar(player, "");
    }

    public void handleMove(Player player, Location to) {
        if (!plugin.getConfig().getBoolean(
                "teleport.delay.cancel-on.move", true
        )) {
            return;
        }

        TeleportData data = pending.get(player.getUniqueId());

        if (data == null || to == null) return;

        Location from = data.startLocation;

        if (!from.getWorld().equals(to.getWorld())
                || from.getX() != to.getX()
                || from.getY() != to.getY()
                || from.getZ() != to.getZ()) {
            cancel(player);
        }
    }

    public void handleDamage(Player player) {
        if (plugin.getMainConfig().getBoolean(
                "teleport.delay.cancel-on.damage"
        )) {
            cancel(player);
        }
    }

    public void handleDeath(Player player) {
        if (plugin.getMainConfig().getBoolean(
                "teleport.delay.cancel-on.death"
        )) {
            cancel(player);
        }
    }

    public void cleanup() {
        for (UUID uuid : pending.keySet().toArray(new UUID[0])) {
            Player player = Bukkit.getPlayer(uuid);

            if (player != null) {
                cancel(player, false);
            } else {
                TeleportData data = pending.remove(uuid);

                if (data != null && data.task != null) {
                    data.task.cancel();
                }
            }
        }
    }

    public void setSpawn(Location location) {
        plugin.getMainConfig().getConfig().set("teleport.spawn.world",
                location.getWorld().getName());

        plugin.getMainConfig().getConfig().set("teleport.spawn.x", location.getX());
        plugin.getMainConfig().getConfig().set("teleport.spawn.y", location.getY());
        plugin.getMainConfig().getConfig().set("teleport.spawn.z", location.getZ());
        plugin.getMainConfig().getConfig().set("teleport.spawn.yaw", location.getYaw());
        plugin.getMainConfig().getConfig().set("teleport.spawn.pitch", location.getPitch());

        plugin.getMainConfig().save();
    }

    public Location getSpawn() {
        String worldName = plugin.getMainConfig().getConfig().getString("teleport.spawn.world");

        if (worldName == null) return null;

        org.bukkit.World world = Bukkit.getWorld(worldName);

        if (world == null) return null;

        return new Location(
                world,
                plugin.getMainConfig().getConfig().getDouble("teleport.spawn.x"),
                plugin.getMainConfig().getConfig().getDouble("teleport.spawn.y"),
                plugin.getMainConfig().getConfig().getDouble("teleport.spawn.z"),
                (float) plugin.getMainConfig().getConfig().getDouble("teleport.spawn.yaw"),
                (float) plugin.getMainConfig().getConfig().getDouble("teleport.spawn.pitch")
        );
    }

}
