package me.kub0vvik.sgcore.kits;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Utils;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.io.IOException;
import java.sql.*;
import java.util.*;

public final class KitManager {
    private final Sgcore plugin;
    private final File file;
    private YamlConfiguration config;
    private final Map<String, Kit> kits = new LinkedHashMap<>();
    private final String databaseUrl;

    public KitManager(Sgcore plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "kits.yml");
        this.databaseUrl = "jdbc:sqlite:" + new File(plugin.getDataFolder(), "kits.db").getAbsolutePath();
        load();
        initializeDatabase();
    }

    public void load() {
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        if (!file.exists()) {
            plugin.saveResource("kits.yml", false);
        }
        config = YamlConfiguration.loadConfiguration(file);
        kits.clear();
        ConfigurationSection section = config.getConfigurationSection("kits");
        if (section == null) return;
        for (String id : section.getKeys(false)) {
            String base = "kits." + id;
            ConfigurationSection kitSection = config.getConfigurationSection(base);
            if (kitSection == null) continue;
            boolean enabled = config.getBoolean(base + ".enabled", true);
            String permission = config.getString(base + ".permission", "");
            long cooldown = Math.max(0L, config.getLong(base + ".cooldown", 0L));
            ItemStack display = createItem(base + ".display", new ItemStack(Material.CHEST));
            List<ItemStack> items = new ArrayList<>();
            for (Map<?, ?> raw : config.getMapList(base + ".items")) {
                ItemStack item = createItem(raw);
                if (item != null) items.add(item);
            }
            int rows = Math.max(1, Math.min(6, config.getInt(base + ".preview.rows", 3)));
            int claimSlot = config.getInt(base + ".preview.claim-slot", rows * 9 - 5);
            ItemStack claim = createItem(base + ".preview.claim-item", new ItemStack(Material.LIME_DYE));
            int displaySlot = config.getInt(base + ".display.slot", -1);
            kits.put(id.toLowerCase(Locale.ROOT), new Kit(id, permission, cooldown, display, displaySlot, List.copyOf(items), enabled, rows, claimSlot, claim));
        }
    }

    private ItemStack createItem(String path, ItemStack fallback) {
        ConfigurationSection s = config.getConfigurationSection(path);
        if (s == null) return fallback;
        Map<String, Object> values = new HashMap<>();
        for (String key : s.getKeys(false)) values.put(key, s.get(key));
        ItemStack item = createItem(values);
        return item == null ? fallback : item;
    }

    private ItemStack createItem(Map<?, ?> raw) {
        Object materialValue = raw.containsKey("material") ? raw.get("material") : "STONE";
        String materialName = String.valueOf(materialValue);
        Material material = Material.matchMaterial(materialName);
        if (material == null || !material.isItem()) {
            plugin.getLogger().warning("Invalid kit item material: " + materialName);
            return null;
        }
        int amount = 1;
        Object amountValue = raw.get("amount");
        if (amountValue instanceof Number n) amount = Math.max(1, Math.min(material.getMaxStackSize(), n.intValue()));
        ItemStack item = new ItemStack(material, amount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            Object name = raw.get("name");
            if (name instanceof String text) meta.setDisplayName(Utils.color(text));
            Object lore = raw.get("lore");
            if (lore instanceof List<?> lines) meta.setLore(lines.stream().map(String::valueOf).map(Utils::color).toList());
            Object enchants = raw.get("enchantments");
            if (enchants instanceof Map<?, ?> map) {
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    Enchantment enchantment = Enchantment.getByName(String.valueOf(entry.getKey()).toUpperCase(Locale.ROOT));
                    if (enchantment != null && entry.getValue() instanceof Number level) meta.addEnchant(enchantment, level.intValue(), true);
                }
            }
            if (Boolean.TRUE.equals(raw.get("hide-attributes"))) meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            item.setItemMeta(meta);
        }
        return item;
    }

    public Map<Integer, ItemStack> getPreviewItems(String id) {
        Map<Integer, ItemStack> result = new LinkedHashMap<>();
        int nextSlot = 0;
        for (Map<?, ?> raw : config.getMapList("kits." + id + ".items")) {
            ItemStack item = createItem(raw);
            if (item == null) continue;
            Object configuredSlot = raw.get("slot");
            int slot = configuredSlot instanceof Number n ? n.intValue() : nextSlot;
            if (slot >= 0 && slot < 54) result.put(slot, item);
            nextSlot = Math.max(nextSlot + 1, slot + 1);
        }
        return result;
    }

    public Collection<Kit> getKits() { return Collections.unmodifiableCollection(kits.values()); }
    public Kit getKit(String id) { return kits.get(id.toLowerCase(Locale.ROOT)); }
    public boolean hasPermission(Player player, Kit kit) { return kit.permission().isBlank() || player.hasPermission(kit.permission()); }
    public boolean isEnabled() { return config.getBoolean("settings.enabled", true); }
    public boolean showLocked() { return config.getBoolean("settings.gui.show-without-permission", true); }
    public int getGuiRows() { return Math.max(1, Math.min(6, config.getInt("settings.gui.rows", 5))); }
    public String getGuiTitle() { return Utils.color(config.getString("settings.gui.title", "&8Zestawy")); }
    public String getPreviewTitle(Kit kit) { return Utils.color(config.getString("settings.gui.preview-title", "&8Zestawy &8» &e{KIT}").replace("{KIT}", kit.id())); }
    public boolean fillerEnabled() { return config.getBoolean("settings.gui.filler.enabled", true); }
    public ItemStack getFiller() { return createItem("settings.gui.filler", new ItemStack(Material.GRAY_STAINED_GLASS_PANE)); }
    public String message(String path) { return Utils.color(config.getString("messages." + path, "")); }
    public String message(String path, Map<String, String> placeholders) { return Utils.color(Utils.replacePlaceholders(config.getString("messages." + path, ""), placeholders)); }

    private Connection connection() throws SQLException { return DriverManager.getConnection(databaseUrl); }
    private void initializeDatabase() {
        try (Connection c = connection(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS kit_cooldowns (uuid TEXT NOT NULL, kit TEXT NOT NULL, expires_at INTEGER NOT NULL, PRIMARY KEY(uuid, kit))");
        } catch (SQLException e) { plugin.getLogger().severe("Could not initialize kits database: " + e.getMessage()); }
    }

    public long getRemaining(Player player, Kit kit) {
        if (kit.cooldownSeconds() <= 0) return 0;
        try (Connection c = connection(); PreparedStatement ps = c.prepareStatement("SELECT expires_at FROM kit_cooldowns WHERE uuid=? AND kit=?")) {
            ps.setString(1, player.getUniqueId().toString()); ps.setString(2, kit.id());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Math.max(0, rs.getLong(1) - System.currentTimeMillis() / 1000L);
            }
        } catch (SQLException e) { plugin.getLogger().warning("Could not read kit cooldown: " + e.getMessage()); }
        return 0;
    }

    public void startCooldown(Player player, Kit kit) {
        if (kit.cooldownSeconds() <= 0) return;
        long expires = System.currentTimeMillis() / 1000L + kit.cooldownSeconds();
        try (Connection c = connection(); PreparedStatement ps = c.prepareStatement("INSERT INTO kit_cooldowns(uuid, kit, expires_at) VALUES(?,?,?) ON CONFLICT(uuid,kit) DO UPDATE SET expires_at=excluded.expires_at")) {
            ps.setString(1, player.getUniqueId().toString()); ps.setString(2, kit.id()); ps.setLong(3, expires); ps.executeUpdate();
        } catch (SQLException e) { plugin.getLogger().severe("Could not save kit cooldown: " + e.getMessage()); }
    }

    public String formatTime(long seconds) {
        long d = seconds / 86400; seconds %= 86400; long h = seconds / 3600; seconds %= 3600; long m = seconds / 60; long s = seconds % 60;
        List<String> parts = new ArrayList<>();
        if (d > 0) parts.add(d + "d"); if (h > 0) parts.add(h + "h"); if (m > 0) parts.add(m + "m"); if (s > 0 || parts.isEmpty()) parts.add(s + "s");
        return String.join(" ", parts);
    }

    public void reload() { load(); }
    public void save() { try { config.save(file); } catch (IOException e) { plugin.getLogger().severe("Could not save kits.yml: " + e.getMessage()); } }
}
