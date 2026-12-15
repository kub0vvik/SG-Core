package me.kub0vvik.sgcore.utils;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.text.DecimalFormat;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class Utils {

    private static JavaPlugin plugin;

    public static void init(JavaPlugin instance) {
        plugin = instance;
    }

    // =========================
    // COLORS
    // =========================

    public static String color(String text) {
        if (text == null) return "";

        return ChatColor.translateAlternateColorCodes('&', text);
    }

    // =========================
    // PLACEHOLDERS
    // =========================

    public static String replacePlaceholders(
            String text,
            Map<String, String> placeholders
    ) {
        if (text == null) return "";

        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            text = text.replace(
                    "{" + entry.getKey() + "}",
                    entry.getValue()
            );
        }

        return text;
    }

    // =========================
    // MESSAGES
    // =========================

    public static void sendMessage(Player player, String message) {
        if (player == null) return;

        player.sendMessage(color(message));
    }

    public static void sendMessage(
            Player player,
            String message,
            Map<String, String> placeholders
    ) {
        if (player == null) return;

        player.sendMessage(color(
                replacePlaceholders(message, placeholders)
        ));
    }

    public static void sendMessage(Player player, List<String> messages) {
        if (player == null) return;

        for (String message : messages) {
            player.sendMessage(color(message));
        }
    }

    public static void sendMessage(Player player, List<String> messages, Map<String, String> placeholders) {
        if (player == null) return;

        for (String message : messages) {
            player.sendMessage(color(
                    replacePlaceholders(message, placeholders)
            ));
        }
    }

    public static void broadcast(String message) {
        Bukkit.broadcastMessage(color(message));
    }

    public static void broadcast(
            String message,
            Map<String, String> placeholders
    ) {
        Bukkit.broadcastMessage(color(
                replacePlaceholders(message, placeholders)
        ));
    }

    public static void broadcast(List<String> messages) {
        for (String message : messages) {
            Bukkit.broadcastMessage(color(message));
        }
    }

    public static void broadcast(List<String> messages, Map<String, String> placeholders) {
        for (String message : messages) {
            Bukkit.broadcastMessage(color(replacePlaceholders(message, placeholders)));
        }
    }

    public static void sendMessageToPermission(String permission, String message) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.hasPermission(permission)) {
                player.sendMessage(message);
            }
        }
    }

    // =========================
    // TITLE / SUBTITLE
    // =========================

    public static void sendTitle(
            Player player,
            String title,
            String subtitle
    ) {
        if (player == null) return;

        player.sendTitle(
                color(title),
                color(subtitle),
                10,
                60,
                10
        );
    }

    public static void sendTitle(
            Player player,
            String title,
            String subtitle,
            int fadeIn,
            int stay,
            int fadeOut
    ) {
        if (player == null) return;

        player.sendTitle(
                color(title),
                color(subtitle),
                fadeIn,
                stay,
                fadeOut
        );
    }

    public static void sendSubtitle(Player player, String subtitle) {
        if (player == null) return;

        player.sendTitle("", color(subtitle), 10, 20, 10);
    }

    // =========================
    // ACTION BAR
    // =========================

    public static void sendActionBar(Player player, String message) {
        if (player == null) return;

        player.spigot().sendMessage(
                ChatMessageType.ACTION_BAR,
                TextComponent.fromLegacyText(color(message))
        );
    }

    // =========================
    // SOUNDS
    // =========================

    public static void playSound(
            Player player,
            Sound sound,
            float volume,
            float pitch
    ) {
        if (player == null || sound == null) return;

        player.playSound(
                player.getLocation(),
                sound,
                volume,
                pitch
        );
    }

    public static void playSound(Player player, Sound sound) {
        playSound(player, sound, 1.0f, 1.0f);
    }

    // =========================
    // ONLINE PLAYERS
    // =========================

    public static Collection<? extends Player> getOnlinePlayers() {
        return Bukkit.getOnlinePlayers();
    }

    public static int getOnlineCount() {
        return Bukkit.getOnlinePlayers().size();
    }

    // =========================
    // NUMBERS
    // =========================

    public static boolean isInt(String text) {
        if (text == null) return false;

        try {
            Integer.parseInt(text);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isDouble(String text) {
        if (text == null) return false;

        try {
            Double.parseDouble(text);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static String formatNumber(double number) {
        return new DecimalFormat("#,###.##").format(number);
    }

    // =========================
    // PLUGIN
    // =========================

    public static JavaPlugin getPlugin() {
        return plugin;
    }
}
