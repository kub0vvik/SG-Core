
package me.kub0vvik.sgcore.managers;

import me.kub0vvik.sgcore.Sgcore;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.File;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class HomeManager {

    private static HomeManager instance;

    private final Sgcore plugin;
    private final String databaseUrl;

    private HomeManager(Sgcore plugin) {
        this.plugin = plugin;

        File database = new File(plugin.getDataFolder(), "homes.db");
        this.databaseUrl = "jdbc:sqlite:" + database.getAbsolutePath();

        initializeDatabase();
    }

    public static HomeManager get(Sgcore plugin) {
        if (instance == null) {
            instance = new HomeManager(plugin);
        }

        return instance;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(databaseUrl);
    }

    private void initializeDatabase() {
        plugin.getDataFolder().mkdirs();

        String sql = """
                CREATE TABLE IF NOT EXISTS homes (
                    uuid TEXT NOT NULL,
                    name TEXT NOT NULL,
                    world TEXT NOT NULL,
                    x REAL NOT NULL,
                    y REAL NOT NULL,
                    z REAL NOT NULL,
                    yaw REAL NOT NULL,
                    pitch REAL NOT NULL,
                    PRIMARY KEY (uuid, name)
                );
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(sql);

            plugin.getLogger().info("Homes database initialized!");

        } catch (SQLException exception) {
            plugin.getLogger().severe(
                    "Could not initialize homes database: "
                            + exception.getMessage()
            );
        }
    }

    public boolean setHome(UUID uuid, String name, Location location) {

        if (location.getWorld() == null) {
            return false;
        }

        String sql = """
                INSERT INTO homes (uuid, name, world, x, y, z, yaw, pitch)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(uuid, name) DO UPDATE SET
                    world = excluded.world,
                    x = excluded.x,
                    y = excluded.y,
                    z = excluded.z,
                    yaw = excluded.yaw,
                    pitch = excluded.pitch;
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, uuid.toString());
            statement.setString(2, normalizeName(name));
            statement.setString(3, location.getWorld().getName());
            statement.setDouble(4, location.getX());
            statement.setDouble(5, location.getY());
            statement.setDouble(6, location.getZ());
            statement.setFloat(7, location.getYaw());
            statement.setFloat(8, location.getPitch());

            statement.executeUpdate();
            return true;

        } catch (SQLException exception) {
            plugin.getLogger().severe(
                    "Could not save home: " + exception.getMessage()
            );
            return false;
        }
    }

    public Location getHome(UUID uuid, String name) {

        String sql = """
                SELECT * FROM homes
                WHERE uuid = ? AND name = ?;
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, uuid.toString());
            statement.setString(2, normalizeName(name));

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    return null;
                }

                World world = Bukkit.getWorld(result.getString("world"));

                if (world == null) {
                    return null;
                }

                return new Location(
                        world,
                        result.getDouble("x"),
                        result.getDouble("y"),
                        result.getDouble("z"),
                        result.getFloat("yaw"),
                        result.getFloat("pitch")
                );
            }

        } catch (SQLException exception) {
            plugin.getLogger().severe(
                    "Could not load home: " + exception.getMessage()
            );
            return null;
        }
    }

    public boolean deleteHome(UUID uuid, String name) {

        String sql = """
                DELETE FROM homes
                WHERE uuid = ? AND name = ?;
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, uuid.toString());
            statement.setString(2, normalizeName(name));

            return statement.executeUpdate() > 0;

        } catch (SQLException exception) {
            plugin.getLogger().severe(
                    "Could not delete home: " + exception.getMessage()
            );
            return false;
        }
    }

    public Map<String, Location> getHomes(UUID uuid) {

        Map<String, Location> homes = new LinkedHashMap<>();

        String sql = """
                SELECT * FROM homes
                WHERE uuid = ?
                ORDER BY name ASC;
                """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, uuid.toString());

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    World world = Bukkit.getWorld(result.getString("world"));

                    if (world == null) {
                        continue;
                    }

                    Location location = new Location(
                            world,
                            result.getDouble("x"),
                            result.getDouble("y"),
                            result.getDouble("z"),
                            result.getFloat("yaw"),
                            result.getFloat("pitch")
                    );

                    homes.put(result.getString("name"), location);
                }
            }

        } catch (SQLException exception) {
            plugin.getLogger().severe(
                    "Could not load homes: " + exception.getMessage()
            );
        }

        return homes;
    }

    public int getHomeCount(UUID uuid) {

        String sql = "SELECT COUNT(*) FROM homes WHERE uuid = ?;";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, uuid.toString());

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }

        } catch (SQLException exception) {
            plugin.getLogger().severe(
                    "Could not count homes: " + exception.getMessage()
            );
            return 0;
        }
    }

    /**
     * Zwraca maksymalny limit domów na podstawie permisji.
     * sgcore.homes.unlimited oznacza brak limitu.
     */
    public int getHomeLimit(org.bukkit.entity.Player player) {

        if (player.hasPermission("sgcore.homes.unlimited")) {
            return Integer.MAX_VALUE;
        }

        int limit = 0;

        for (int i = 1; i <= 100; i++) {
            if (player.hasPermission("sgcore.homes." + i)) {
                limit = Math.max(limit, i);
            }
        }

        return limit;
    }

    public boolean hasHome(UUID uuid, String name) {

        String sql = """
            SELECT 1 FROM homes
            WHERE uuid = ? AND name = ?
            LIMIT 1;
            """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, uuid.toString());
            statement.setString(2, normalizeName(name));

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }

        } catch (SQLException exception) {
            plugin.getLogger().severe(
                    "Could not check home: " + exception.getMessage()
            );
            return false;
        }
    }

    private String normalizeName(String name) {
        return name.toLowerCase(java.util.Locale.ROOT);
    }
}
