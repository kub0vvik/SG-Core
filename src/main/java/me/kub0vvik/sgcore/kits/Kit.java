package me.kub0vvik.sgcore.kits;

import org.bukkit.inventory.ItemStack;
import java.util.List;

public record Kit(String id, String permission, long cooldownSeconds,
                  ItemStack displayItem, int displaySlot, List<ItemStack> items,
                  boolean enabled, int previewRows, int claimSlot,
                  ItemStack claimItem) { }
