package me.kub0vvik.sgcore.managers;

import me.kub0vvik.sgcore.Sgcore;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class HelpopManager {

    private static HelpopManager instance;

    private final Sgcore plugin;
    private final HttpClient httpClient;

    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    private HelpopManager(Sgcore plugin) {
        this.plugin = plugin;
        this.httpClient = HttpClient.newHttpClient();
    }

    public static HelpopManager get(Sgcore plugin) {
        if (instance == null) {
            instance = new HelpopManager(plugin);
        }

        return instance;
    }

    public boolean isOnCooldown(Player player) {
        long cooldown = plugin.getMainConfig().getLong("helpop.cooldown");
        long lastUsed = cooldowns.getOrDefault(player.getUniqueId(), 0L);

        return System.currentTimeMillis() - lastUsed < cooldown * 1000L;
    }

    public long getRemainingCooldown(Player player) {
        long cooldown = plugin.getMainConfig().getLong("helpop.cooldown");
        long lastUsed = cooldowns.getOrDefault(player.getUniqueId(), 0L);

        long remaining = (cooldown * 1000L)
                - (System.currentTimeMillis() - lastUsed);

        return Math.max(0, (remaining + 999) / 1000);
    }

    public boolean sendReport(Player player, String message) {

        String webhookUrl = plugin.getMainConfig().getString(
                "helpop.webhook-url"
        );

        if (webhookUrl == null || webhookUrl.isBlank()) {
            return false;
        }

        try {
            URI uri = URI.create(webhookUrl);

            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || !"discord.com".equalsIgnoreCase(uri.getHost())
                    && !"discordapp.com".equalsIgnoreCase(uri.getHost())) {
                return false;
            }
        } catch (IllegalArgumentException exception) {
            return false;
        }

        if (isOnCooldown(player)) {
            return false;
        }

        cooldowns.put(player.getUniqueId(), System.currentTimeMillis());

        Location location = player.getLocation();

        String world = location.getWorld() != null
                ? location.getWorld().getName()
                : "Unknown";

        String coordinates = String.format(
                "%d, %d, %d",
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ()
        );

        notifyAdministrators(player, message);

        String payload = buildDiscordEmbed(
                player,
                message,
                world,
                coordinates
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(webhookUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        payload,
                        StandardCharsets.UTF_8
                ))
                .build();

        httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() < 200
                            || response.statusCode() >= 300) {
                        plugin.getLogger().warning(
                                "HelpOP webhook returned HTTP "
                                        + response.statusCode()
                        );
                    }
                })
                .exceptionally(exception -> {
                    plugin.getLogger().warning(
                            "Could not send HelpOP webhook: "
                                    + exception.getMessage()
                    );
                    return null;
                });

        return true;
    }

    private void notifyAdministrators(Player player, String message) {

        Map<String, String> placeholders = Map.of(
                "PLAYER", player.getName(),
                "MESSAGE", message
        );

        String notification = plugin.getMainConfig().getMessage(
                "commands.helpop.admin-notification",
                placeholders
        );

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.hasPermission("sgcore.helpop.notify")) {
                online.sendMessage(notification);
            }
        }
    }

    private String buildDiscordEmbed(
            Player player,
            String message,
            String world,
            String coordinates
    ) {

        String playerName = escapeJson(player.getName());
        String uuid = player.getUniqueId().toString();
        String escapedMessage = escapeJson(message);
        String escapedWorld = escapeJson(world);

        return """
                {
                  "username": "SGCore | HelpOP",
                  "allowed_mentions": {
                    "parse": []
                  },
                  "embeds": [
                    {
                      "title": "Nowe zgłoszenie HelpOP",
                      "color": 11730954,
                      "fields": [
                        {
                          "name": "Gracz",
                          "value": "%s",
                          "inline": true
                        },
                        {
                          "name": "UUID",
                          "value": "%s",
                          "inline": true
                        },
                        {
                          "name": "Wiadomość",
                          "value": "%s",
                          "inline": false
                        },
                        {
                          "name": "Świat",
                          "value": "%s",
                          "inline": true
                        },
                        {
                          "name": "Koordynaty",
                          "value": "%s",
                          "inline": true
                        }
                      ],
                      "footer": {
                        "text": "SGCore HelpOP"
                      }
                    }
                  ]
                }
                """.formatted(
                playerName,
                uuid,
                escapedMessage,
                escapedWorld,
                coordinates
        );
    }

    private String escapeJson(String text) {
        if (text == null) {
            return "";
        }

        StringBuilder result = new StringBuilder();

        for (char c : text.toCharArray()) {
            switch (c) {
                case '"' -> result.append("\\\"");
                case '\\' -> result.append("\\\\");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\t' -> result.append("\\t");
                default -> {
                    if (c < 0x20) {
                        result.append(String.format("\\u%04x", (int) c));
                    } else {
                        result.append(c);
                    }
                }
            }
        }

        return result.toString();
    }
}
