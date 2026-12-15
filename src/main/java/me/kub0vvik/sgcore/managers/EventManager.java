
package me.kub0vvik.sgcore.managers;

import me.kub0vvik.sgcore.Sgcore;
import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

public class EventManager {

    private final Sgcore plugin;

    public EventManager(Sgcore plugin) {
        this.plugin = plugin;
    }

    /**
     * Rejestruje pojedynczy listener.
     */
    public void register(Listener listener) {
        Bukkit.getPluginManager().registerEvents(listener, plugin);
    }

    /**
     * Rejestruje wiele listenerów.
     */
    public void register(Listener... listeners) {
        for (Listener listener : listeners) {
            register(listener);
        }
    }

    /**
     * Wyrejestrowuje listener.
     */
    public void unregister(Listener listener) {
        HandlerList.unregisterAll(listener);
    }
}
