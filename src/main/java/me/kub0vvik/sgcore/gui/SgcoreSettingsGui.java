
package me.kub0vvik.sgcore.gui;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Utils;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class SgcoreSettingsGui implements Listener {

    private final Sgcore plugin;

    private final int CHAT_SLOT;
    private final int COMBATLOG_SLOT;
    private final int CLOSE_SLOT;

    public SgcoreSettingsGui(Sgcore plugin) {
        this.plugin = plugin;

        CHAT_SLOT = plugin.getMainConfig().getInt(
                "commands.sgcore.settings.items.chat.slot"
        );

        COMBATLOG_SLOT = plugin.getMainConfig().getInt(
                "commands.sgcore.settings.items.combatlog.slot"
        );

        CLOSE_SLOT = plugin.getMainConfig().getInt(
                "commands.sgcore.settings.items.close.slot"
        );

        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    // =========================
    // OPEN GUI
    // =========================

    public void open(Player player) {

        Inventory inventory = Bukkit.createInventory(
                new SettingsHolder(),
                plugin.getMainConfig().getInt(
                        "commands.sgcore.settings.size"
                ),
                plugin.getMainConfig().getMessage(
                        "commands.sgcore.settings.title"
                )
        );

        inventory.setItem(CHAT_SLOT, createToggleItem(
                "chat",
                plugin.getMainConfig().getConfig()
                        .getBoolean("chat.enabled", true)
        ));

        inventory.setItem(COMBATLOG_SLOT, createToggleItem(
                "combatlog",
                plugin.getMainConfig().getConfig()
                        .getBoolean("combatlog.enabled", true)
        ));

        inventory.setItem(CLOSE_SLOT, createItem("close"));

        player.openInventory(inventory);
    }

    // =========================
    // CREATE TOGGLE ITEM
    // =========================

    private ItemStack createToggleItem(String path, boolean enabled) {

        String base = "commands.sgcore.settings.items." + path;

        Material material = Material.valueOf(
                plugin.getMainConfig().getString(
                        base + (enabled ? ".material-enabled" : ".material-disabled")
                )
        );

        String name = plugin.getMainConfig().getMessage(
                base + ".name"
        );

        String status = enabled
                ? plugin.getMainConfig().getMessage("commands.sgcore.settings.status.enabled")
                : plugin.getMainConfig().getMessage("commands.sgcore.settings.status.disabled");

        List<String> lore = plugin.getMainConfig().getStringList(
                base + ".lore"
        );

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name);

            meta.setLore(lore.stream()
                    .map(line -> Utils.color(
                            line.replace("{STATUS}", status)
                    ))
                    .toList());

            item.setItemMeta(meta);
        }

        return item;
    }

    // =========================
    // CREATE ITEM
    // =========================

    private ItemStack createItem(String path) {

        String base = "commands.sgcore.settings.items." + path;

        Material material = Material.valueOf(
                plugin.getMainConfig().getString(base + ".material")
        );

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(
                    plugin.getMainConfig().getMessage(base + ".name")
            );

            meta.setLore(
                    plugin.getMainConfig().getStringList(base + ".lore")
                            .stream()
                            .map(Utils::color)
                            .toList()
            );

            item.setItemMeta(meta);
        }

        return item;
    }

    // =========================
    // CLICK EVENTS
    // =========================

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {

        if (!(event.getView().getTopInventory().getHolder()
                instanceof SettingsHolder)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        int slot = event.getRawSlot();

        if (slot == CHAT_SLOT) {
            toggleSetting(player, "chat.enabled");

        } else if (slot == COMBATLOG_SLOT) {
            toggleSetting(player, "combatlog.enabled");
            plugin.getCombatLogManager().clearAll();

        } else if (slot == CLOSE_SLOT) {
            player.closeInventory();
        }
    }

    // =========================
    // TOGGLE SETTING
    // =========================

    private void toggleSetting(Player player, String path) {

        boolean current = plugin.getMainConfig()
                .getConfig()
                .getBoolean(path, true);

        plugin.getMainConfig().getConfig().set(path, !current);
        plugin.getMainConfig().save();

        player.playSound(
                player.getLocation(),
                Sound.BLOCK_NOTE_BLOCK_PLING,
                1.0f,
                1.5f
        );

        open(player);
    }

    // =========================
    // DRAG EVENT
    // =========================

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {

        if (event.getView().getTopInventory().getHolder()
                instanceof SettingsHolder) {
            event.setCancelled(true);
        }
    }

    // =========================
    // HOLDER
    // =========================

    private static class SettingsHolder implements InventoryHolder {

        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}
