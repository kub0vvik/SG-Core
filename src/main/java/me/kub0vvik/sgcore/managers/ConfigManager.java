package me.kub0vvik.sgcore.managers;

import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class ConfigManager {

    private final JavaPlugin plugin;
    private final String fileName;

    private File file;
    private FileConfiguration config;

    public ConfigManager(JavaPlugin plugin, String fileName) {
        this.plugin = plugin;
        this.fileName = fileName;
        load();
    }

    // Ładowanie konfiguracji
    public void load() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        file = new File(plugin.getDataFolder(), fileName);

        if (!file.exists()) {
            if (plugin.getResource(fileName) != null) {
                plugin.saveResource(fileName, false);
            } else {
                try {
                    file.createNewFile();
                } catch (IOException e) {
                    plugin.getLogger().severe(
                            "Nie można utworzyć pliku " + fileName
                    );
                    e.printStackTrace();
                }
            }
        }

        config = YamlConfiguration.loadConfiguration(file);
    }

    // Przeładowanie konfiguracji
    public void reload() {
        config = YamlConfiguration.loadConfiguration(file);
    }

    // Zapisywanie konfiguracji
    public void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe(
                    "Nie można zapisać pliku " + fileName
            );
            e.printStackTrace();
        }
    }

    // Pobieranie konfiguracji
    public FileConfiguration getConfig() {
        return config;
    }

    // Pobieranie String
    public String getString(String path) {
        return config.getString(path);
    }

    public String getString(String path, String def) {
        return config.getString(path, def);
    }

    // Pobieranie wiadomości z kolorami
    public String getMessage(String path) {
        return color(getString(path, ""));
    }

    // Pobieranie wiadomości ze zmiennymi
    public String getMessage(String path, Map<String, String> placeholders) {
        String message = getString(path, "");

        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            message = message.replace(
                    "{" + entry.getKey() + "}",
                    entry.getValue()
            );
        }

        return color(message);
    }

    // Pobieranie liczb
    public int getInt(String path) {
        return config.getInt(path);
    }

    public double getDouble(String path) {
        return config.getDouble(path);
    }

    public long getLong(String path) {
        return config.getLong(path);
    }

    // Pobieranie boolean
    public boolean getBoolean(String path) {
        return config.getBoolean(path);
    }

    // Pobieranie list
    public List<String> getStringList(String path) {
        return config.getStringList(path);
    }

    // Pobieranie sekcji
    public ConfigurationSection getSection(String path) {
        return config.getConfigurationSection(path);
    }

    // Sprawdzanie klucza
    public boolean contains(String path) {
        return config.contains(path);
    }

    // Ustawianie wartości
    public void set(String path, Object value) {
        config.set(path, value);
    }

    // Kolorowanie tekstu
    public String color(String text) {
        if (text == null) return "";

        return ChatColor.translateAlternateColorCodes('&', text);
    }

    // Pobieranie nazwy pliku
    public String getFileName() {
        return fileName;
    }

    // Pobieranie obiektu File
    public File getFile() {
        return file;
    }
}
