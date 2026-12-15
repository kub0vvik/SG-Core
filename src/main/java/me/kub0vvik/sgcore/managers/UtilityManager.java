
package me.kub0vvik.sgcore.managers;

import me.kub0vvik.sgcore.Sgcore;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class UtilityManager {

    private static UtilityManager instance;

    private final Sgcore plugin;

    // Prywatne wiadomości
    private final Map<UUID, UUID> lastMessages = new HashMap<>();

    // Ignorowani gracze
    private final Map<UUID, Set<UUID>> ignored = new HashMap<>();

    // TPA
    private final Map<UUID, UUID> requests = new HashMap<>();
    private final Set<UUID> activeRequests = new HashSet<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private final Set<UUID> disabledTpa = new HashSet<>();
    private final Map<UUID, BukkitTask> expirationTasks = new HashMap<>();

    private File ignoreFile;
    private YamlConfiguration ignoreConfig;

    private UtilityManager(Sgcore plugin) {
        this.plugin = plugin;
        loadIgnores();
    }

    public static UtilityManager get(Sgcore plugin) {
        if (instance == null) {
            instance = new UtilityManager(plugin);
        }
        return instance;
    }

    // ==========================================
    // MESSAGES
    // ==========================================

    public void setLastMessage(Player sender, Player receiver) {
        lastMessages.put(sender.getUniqueId(), receiver.getUniqueId());
        lastMessages.put(receiver.getUniqueId(), sender.getUniqueId());
    }

    public Player getLastMessage(Player player) {
        UUID uuid = lastMessages.get(player.getUniqueId());

        if (uuid == null) return null;

        return Bukkit.getPlayer(uuid);
    }

    // ==========================================
    // IGNORE
    // ==========================================

    private void loadIgnores() {
        ignoreFile = new File(plugin.getDataFolder(), "ignored.yml");

        if (!ignoreFile.exists()) {
            plugin.getDataFolder().mkdirs();

            try {
                ignoreFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Nie udało się utworzyć ignored.yml!");
                e.printStackTrace();
            }
        }

        ignoreConfig = YamlConfiguration.loadConfiguration(ignoreFile);

        for (String key : ignoreConfig.getKeys(false)) {
            try {
                UUID player = UUID.fromString(key);
                Set<UUID> list = new HashSet<>();

                for (String value : ignoreConfig.getStringList(key)) {
                    list.add(UUID.fromString(value));
                }

                ignored.put(player, list);

            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Nieprawidłowy UUID w ignored.yml: " + key);
            }
        }
    }

    private void saveIgnores() {
        for (String key : new HashSet<>(ignoreConfig.getKeys(false))) {
            ignoreConfig.set(key, null);
        }

        for (UUID uuid : ignored.keySet()) {
            ignoreConfig.set(
                    uuid.toString(),
                    ignored.get(uuid).stream()
                            .map(UUID::toString)
                            .toList()
            );
        }

        try {
            ignoreConfig.save(ignoreFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Nie udało się zapisać ignored.yml!");
            e.printStackTrace();
        }
    }

    public boolean isIgnoring(Player player, Player target) {
        return ignored.getOrDefault(
                player.getUniqueId(), Collections.emptySet()
        ).contains(target.getUniqueId());
    }

    public boolean toggleIgnore(Player player, Player target) {
        UUID uuid = player.getUniqueId();
        UUID targetUUID = target.getUniqueId();

        Set<UUID> list = ignored.computeIfAbsent(
                uuid, k -> new HashSet<>()
        );

        boolean removed;

        if (list.contains(targetUUID)) {
            list.remove(targetUUID);
            removed = true;
        } else {
            list.add(targetUUID);
            removed = false;
        }

        saveIgnores();
        return removed;
    }

    public Set<UUID> getIgnored(Player player) {
        return Collections.unmodifiableSet(
                ignored.getOrDefault(player.getUniqueId(), Collections.emptySet())
        );
    }

    // ==========================================
    // TPA
    // ==========================================

    public enum TpaResult {
        SUCCESS,
        COOLDOWN,
        SELF,
        ALREADY_ACTIVE,
        DISABLED,
        OFFLINE,
        NO_REQUEST,
        EXPIRED
    }

    public TpaResult createRequest(Player sender, Player target) {
        UUID senderUUID = sender.getUniqueId();
        UUID targetUUID = target.getUniqueId();

        if (senderUUID.equals(targetUUID)) {
            return TpaResult.SELF;
        }

        if (!target.isOnline()) {
            return TpaResult.OFFLINE;
        }

        if (disabledTpa.contains(targetUUID)) {
            return TpaResult.DISABLED;
        }

        long now = System.currentTimeMillis();
        long cooldown = plugin.getMainConfig()
                .getInt("teleport.tpa-cooldown") * 1000L;

        long lastUse = cooldowns.getOrDefault(senderUUID, 0L);

        if (now - lastUse < cooldown) {
            return TpaResult.COOLDOWN;
        }

        if (activeRequests.contains(senderUUID)
                || activeRequests.contains(targetUUID)) {
            return TpaResult.ALREADY_ACTIVE;
        }

        int expiration = plugin.getMainConfig()
                .getInt("teleport.request-expiration");

        requests.put(targetUUID, senderUUID);

        activeRequests.add(senderUUID);
        activeRequests.add(targetUUID);

        cooldowns.put(senderUUID, now);

        BukkitTask task = Bukkit.getScheduler().runTaskLater(
                plugin,
                () -> {
                    UUID requester = requests.get(targetUUID);

                    if (requester != null && requester.equals(senderUUID)) {
                        removeRequest(targetUUID);
                    }
                },
                expiration * 20L
        );

        expirationTasks.put(targetUUID, task);

        return TpaResult.SUCCESS;
    }

    public TpaResult acceptRequest(Player target) {
        UUID targetUUID = target.getUniqueId();
        UUID senderUUID = requests.get(targetUUID);

        if (senderUUID == null) {
            return TpaResult.NO_REQUEST;
        }

        Player sender = Bukkit.getPlayer(senderUUID);

        if (sender == null || !sender.isOnline()) {
            removeRequest(targetUUID);
            return TpaResult.OFFLINE;
        }

        removeRequest(targetUUID);

        boolean started = TeleportManager.get(plugin).teleport(
                sender,
                target.getLocation()
        );

        if (!started) {
            return TpaResult.ALREADY_ACTIVE;
        }

        return TpaResult.SUCCESS;
    }

    public TpaResult denyRequest(Player target) {
        UUID targetUUID = target.getUniqueId();

        if (!requests.containsKey(targetUUID)) {
            return TpaResult.NO_REQUEST;
        }

        removeRequest(targetUUID);
        return TpaResult.SUCCESS;
    }

    private void removeRequest(UUID targetUUID) {
        UUID senderUUID = requests.remove(targetUUID);

        if (senderUUID != null) {
            activeRequests.remove(senderUUID);
            activeRequests.remove(targetUUID);
        }

        BukkitTask task = expirationTasks.remove(targetUUID);

        if (task != null) {
            task.cancel();
        }
    }

    public void setTpaEnabled(Player player, boolean enabled) {
        UUID uuid = player.getUniqueId();

        if (enabled) {
            disabledTpa.remove(uuid);
            return;
        }

        disabledTpa.add(uuid);

        // Usuwanie prośby otrzymanej
        removeRequest(uuid);

        // Usuwanie prośby wysłanej
        UUID outgoingTarget = null;

        for (Map.Entry<UUID, UUID> entry : requests.entrySet()) {
            if (entry.getValue().equals(uuid)) {
                outgoingTarget = entry.getKey();
                break;
            }
        }

        if (outgoingTarget != null) {
            removeRequest(outgoingTarget);
        }
    }

    public boolean isTpaEnabled(Player player) {
        return !disabledTpa.contains(player.getUniqueId());
    }

    public void cleanup() {
        for (BukkitTask task : expirationTasks.values()) {
            task.cancel();
        }

        expirationTasks.clear();
        requests.clear();
        activeRequests.clear();
    }

    public Player getRequester(Player target) {
        UUID uuid = requests.get(target.getUniqueId());

        return uuid == null ? null : Bukkit.getPlayer(uuid);
    }
}
