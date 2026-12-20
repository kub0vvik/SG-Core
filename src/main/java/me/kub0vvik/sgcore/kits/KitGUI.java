package me.kub0vvik.sgcore.kits;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public final class KitGUI implements Listener {
    private final Sgcore plugin;
    private final KitManager manager;

    public KitGUI(Sgcore plugin, KitManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    public void open(Player player) {
        if (!manager.isEnabled()) { player.sendMessage(manager.message("disabled")); return; }
        MainHolder holder = new MainHolder();
        Inventory inv = Bukkit.createInventory(holder, manager.getGuiRows() * 9, manager.getGuiTitle());
        holder.inventory = inv;
        if (manager.fillerEnabled()) for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, manager.getFiller());
        int slot = 0;
        for (Kit kit : manager.getKits()) {
            if (!kit.enabled() || (!manager.hasPermission(player, kit) && !manager.showLocked())) continue;
            int targetSlot = kit.displaySlot() >= 0 ? kit.displaySlot() : slot;
            if (targetSlot < 0 || targetSlot >= inv.getSize()) continue;
            if (kit.displaySlot() < 0) {
                while (targetSlot < inv.getSize() && inv.getItem(targetSlot) != null && manager.fillerEnabled()) targetSlot++;
            }
            if (targetSlot >= inv.getSize()) break;
            ItemStack icon = kit.displayItem().clone();
            ItemMeta meta = icon.getItemMeta();
            if (meta != null) {
                List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
                long remaining = manager.getRemaining(player, kit);
                lore.add("");
                if (!manager.hasPermission(player, kit)) lore.add(Utils.color("&cNie posiadasz wymaganej permisji."));
                else if (remaining > 0) lore.add(Utils.color("&cDostępny za: &f" + manager.formatTime(remaining)));
                else lore.add(Utils.color("&aKliknij, aby zobaczyć zestaw!"));
                meta.setLore(lore); icon.setItemMeta(meta);
            }
            inv.setItem(targetSlot, icon);
            holder.kitBySlot.put(targetSlot, kit.id());
            slot = Math.max(slot + 1, targetSlot + 1);
        }
        player.openInventory(inv);
    }

    private void openPreview(Player player, Kit kit) {
        PreviewHolder holder = new PreviewHolder(kit.id());
        Inventory inv = Bukkit.createInventory(holder, kit.previewRows() * 9,
                manager.getPreviewTitle(kit));
        holder.inventory = inv;
        manager.getPreviewItems(kit.id()).forEach((slot, item) -> {
            if (slot < inv.getSize() && slot != kit.claimSlot()) inv.setItem(slot, item.clone());
        });
        if (kit.claimSlot() >= 0 && kit.claimSlot() < inv.getSize()) {
            ItemStack claim = kit.claimItem().clone();
            ItemMeta meta = claim.getItemMeta();
            if (meta != null) {
                List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
                long remaining = manager.getRemaining(player, kit);
                lore.add("");
                lore.add(Utils.color(remaining > 0 ? "&cDostępny za: &f" + manager.formatTime(remaining) : "&aMożesz odebrać zestaw!"));
                meta.setLore(lore); claim.setItemMeta(meta);
            }
            inv.setItem(kit.claimSlot(), claim);
        }
        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof MainHolder) && !(top.getHolder() instanceof PreviewHolder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player) || event.getClickedInventory() != top) return;
        if (top.getHolder() instanceof MainHolder holder) {
            String id = holder.kitBySlot.get(event.getRawSlot());
            if (id == null) return;
            Kit kit = manager.getKit(id);
            if (kit == null) return;
            if (!manager.hasPermission(player, kit)) { player.sendMessage(manager.message("no-permission")); return; }
            openPreview(player, kit);
        } else if (top.getHolder() instanceof PreviewHolder holder) {
            Kit kit = manager.getKit(holder.kitId);
            if (kit == null || event.getRawSlot() != kit.claimSlot()) return;
            if (!manager.hasPermission(player, kit)) { player.sendMessage(manager.message("no-permission")); return; }
            long remaining = manager.getRemaining(player, kit);
            if (remaining > 0) {
                player.sendMessage(manager.message("cooldown", Map.of("KIT", kit.id(), "TIME", manager.formatTime(remaining))));
                return;
            }
            for (ItemStack item : kit.items()) {
                Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item.clone());
                leftovers.values().forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
            }
            manager.startCooldown(player, kit);
            player.sendMessage(manager.message("claimed", Map.of("KIT", kit.id())));
            player.closeInventory();
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof MainHolder || event.getView().getTopInventory().getHolder() instanceof PreviewHolder) event.setCancelled(true);
    }

    private static final class MainHolder implements InventoryHolder {
        private Inventory inventory;
        private final Map<Integer, String> kitBySlot = new HashMap<>();
        @Override public Inventory getInventory() { return inventory; }
    }
    private static final class PreviewHolder implements InventoryHolder {
        private Inventory inventory; private final String kitId;
        private PreviewHolder(String kitId) { this.kitId = kitId; }
        @Override public Inventory getInventory() { return inventory; }
    }
}
