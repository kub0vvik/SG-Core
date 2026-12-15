
package me.kub0vvik.sgcore.utils;

import me.kub0vvik.sgcore.Sgcore;
import org.bukkit.command.CommandSender;

import java.util.Map;

public class Logger {

    private static Sgcore plugin;

    public static void init(Sgcore instance) {
        plugin = instance;
    }

    public enum LogType {
        _SUCCESS,
        _INFO,
        _WARN,
        _ERROR
    }

    public static void Out(
            LogType logType,
            String message,
            CommandSender sender
    ) {

        String path = switch (logType) {
            case _SUCCESS -> "logger.success";
            case _INFO -> "logger.info";
            case _WARN -> "logger.warn";
            case _ERROR -> "logger.error";
        };

        String formattedMessage = plugin.getMainConfig().getMessage(
                path,
                Map.of(
                        "PREFIX", getPrefix(),
                        "MESSAGE", message
                )
        );

        sender.sendMessage(ChatUtil.color(formattedMessage));
    }

    public static String getPrefix() {
        return plugin.getMainConfig().getMessage("logger.prefix");
    }
}
