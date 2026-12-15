package me.kub0vvik.sgcore.utils;

import org.bukkit.ChatColor;

import java.util.List;
import java.util.stream.Collectors;

public final class ChatUtil {

    private ChatUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static String color(String text) {
        if (text == null) {
            return "";
        }

        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public static List<String> color(List<String> texts) {
        return texts.stream()
                .map(ChatUtil::color)
                .collect(Collectors.toList());
    }

    public static String strip(String text) {
        if (text == null) {
            return "";
        }

        return ChatColor.stripColor(color(text));
    }
}