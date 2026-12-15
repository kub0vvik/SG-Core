package me.kub0vvik.sgcore.managers;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {

    private final Map<String, Map<UUID, Long>> cooldowns = new HashMap<>();

    public void setCooldown(UUID uuid, String key, int seconds) {
        long expiration = System.currentTimeMillis() + (seconds * 1000L);

        cooldowns
                .computeIfAbsent(key, k -> new HashMap<>())
                .put(uuid, expiration);
    }

    public boolean hasCooldown(UUID uuid, String key) {
        Map<UUID, Long> players = cooldowns.get(key);

        if (players == null) return false;

        Long expiration = players.get(uuid);

        if (expiration == null) return false;

        if (expiration <= System.currentTimeMillis()) {
            players.remove(uuid);
            return false;
        }

        return true;
    }

    public long getRemaining(UUID uuid, String key) {
        if (!hasCooldown(uuid, key)) return 0;

        return (cooldowns.get(key).get(uuid) - System.currentTimeMillis()) / 1000;
    }

    public void removeCooldown(UUID uuid, String key) {
        Map<UUID, Long> players = cooldowns.get(key);

        if (players != null) {
            players.remove(uuid);
        }
    }
}