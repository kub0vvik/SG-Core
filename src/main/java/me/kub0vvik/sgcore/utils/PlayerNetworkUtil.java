package me.kub0vvik.sgcore.utils;

import org.bukkit.entity.Player;

import java.net.InetSocketAddress;
import java.net.SocketAddress;

public class PlayerNetworkUtil {

    private PlayerNetworkUtil() {}

    public static String getIp(Player player) {
        InetSocketAddress address = getAddress(player);

        if (address == null || address.getAddress() == null) {
            return "Nieznane";
        }

        return address.getAddress().getHostAddress();
    }

    public static int getPort(Player player) {
        InetSocketAddress address = getAddress(player);

        if (address == null) {
            return -1;
        }

        return address.getPort();
    }

    public static int getPing(Player player) {
        return player.getPing();
    }

    public static String getFullAddress(Player player) {
        InetSocketAddress address = getAddress(player);

        if (address == null) {
            return "Nieznane";
        }

        return address.getAddress() != null
                ? address.getAddress().getHostAddress() + ":" + address.getPort()
                : address.getHostString() + ":" + address.getPort();
    }

    public static String getServerAddress(Player player) {
        if (player.getServer() == null ||
                player.getServer().getIp() == null) {
            return "Nieznane";
        }

        return player.getServer().getIp();
    }
    
    public static InetSocketAddress getAddress(Player player) {
        SocketAddress address = player.getAddress();

        if (address instanceof InetSocketAddress inetAddress) {
            return inetAddress;
        }

        return null;
    }
}
