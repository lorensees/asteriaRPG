package com.asteria.items;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;

/** NBT-backed rarity metadata. The server decides rarity when creating loot. */
public final class ItemRarityData {
    private static final String KEY = "AsteriaRarity";

    private ItemRarityData() {}

    public static void set(ItemStack stack, ItemRarity rarity) {
        if (stack == null || stack.isEmpty() || rarity == null) return;
        stack.getOrCreateTag().putString(KEY, rarity.getKey());
    }

    public static ItemRarity get(ItemStack stack) {
        if (stack == null || stack.isEmpty() || stack.getTag() == null
                || !stack.getTag().contains(KEY, 8)) return ItemRarity.COMMON;
        return ItemRarity.byKey(stack.getTag().getString(KEY));
    }
}
