
package me.kub0vvik.sgcore.gui;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Utils;

import org.bukkit.Bukkit;
import org.bukkit.Material;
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
import java.util.Map;

public class SgcoreAdminGui implements Listener {

    private final Sgcore plugin;
    private final Integer RELOAD_SLOT;
    private final Integer INFO_SLOT;
    private final Integer SETTINGS_SLOT;
    private final Integer CLOSE_SLOT;
    private final SgcoreSettingsGui settingsGui;

    // =========================
    // GUI SETTINGS
    // =========================

    public SgcoreAdminGui(Sgcore plugin) {
        this.plugin = plugin;
        this.settingsGui = new SgcoreSettingsGui(plugin);

        RELOAD_SLOT = plugin.getMainConfig().getInt(
                "commands.sgcore.gui.items.reload.slot"
        );

        INFO_SLOT = plugin.getMainConfig().getInt(
                "commands.sgcore.gui.items.info.slot"
        );

        SETTINGS_SLOT = plugin.getMainConfig().getInt(
                "commands.sgcore.gui.items.settings.slot"
        );

        CLOSE_SLOT = plugin.getMainConfig().getInt(
                "commands.sgcore.gui.items.close.slot"
        );


        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    // =========================
    // OPEN GUI
    // =========================

    public void open(Player player) {
        Inventory inventory = Bukkit.createInventory(
                new AdminHolder(),
                plugin.getMainConfig().getInt("commands.sgcore.gui.size"),
                plugin.getMainConfig().getMessage("commands.sgcore.gui.title")
        );

        inventory.setItem(RELOAD_SLOT, createItem("reload"));
        inventory.setItem(INFO_SLOT, createItem("info"));
        inventory.setItem(SETTINGS_SLOT, createItem("settings"));
        inventory.setItem(CLOSE_SLOT, createItem("close"));

        player.openInventory(inventory);
    }

    // =========================
    // CREATE ITEM
    // =========================

    private ItemStack createItem(String path) {

        String base = "commands.sgcore.gui.items." + path;

        Material material = Material.valueOf(
                plugin.getMainConfig().getString(base + ".material")
        );

        String name = plugin.getMainConfig().getMessage(base + ".name");

        List<String> lore = plugin.getMainConfig()
                .getStringList(base + ".lore");

        Map<String, String> placeholders = Map.of(
                "VERSION", plugin.getDescription().getVersion(),
                "ONLINE", String.valueOf(Bukkit.getOnlinePlayers().size())
        );

        lore = lore.stream()
                .map(line -> Utils.color(
                        Utils.replacePlaceholders(line, placeholders)
                ))
                .toList();

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name);

            meta.setLore(lore.stream()
                    .map(Utils::color)
                    .toList());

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
                instanceof AdminHolder)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        // Only top inventory
        if (event.getClickedInventory() == null ||
                event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        int slot = event.getRawSlot();

        if (slot == RELOAD_SLOT) {
            reloadPlugin(player);

        } else if (slot == INFO_SLOT) {
            // Information item - currently no action

        } else if (slot == SETTINGS_SLOT) {
            settingsGui.open(player);
        } else if (slot == CLOSE_SLOT) {
            player.closeInventory();
        }
    }

    // =========================
    // DRAG EVENT
    // =========================

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {

        if (event.getView().getTopInventory().getHolder()
                instanceof AdminHolder) {
            event.setCancelled(true);
        }
    }

    // =========================
    // RELOAD
    // =========================

    private void reloadPlugin(Player player) {

        plugin.getMainConfig().reload();
        if (plugin.getKitManager() != null) plugin.getKitManager().reload();

        // Tutaj możesz dodać przeładowanie pozostałych plików:
        // plugin.getMessages().reload();
        // plugin.getGui().reload();

        player.sendMessage(Utils.color(
                plugin.getMainConfig().getMessage(
                        "commands.sgcore.messages.reload_success",
                        Map.of(
                                "PREFIX", plugin.getMainConfig().getMessage("logger.prefix")
                        ))));

        player.playSound(
                player.getLocation(),
                org.bukkit.Sound.ENTITY_PLAYER_LEVELUP,
                1.0f,
                1.0f
        );

        player.closeInventory();
    }

    // =========================
    // GUI HOLDER
    // =========================

    private static class AdminHolder implements InventoryHolder {

        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}
