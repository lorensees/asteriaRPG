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
        if (stack == null || stack.isEmpty()) return ItemRarity.COMMON;
        if (stack.getTag() != null && stack.getTag().contains(KEY, 8)) {
            return ItemRarity.byKey(stack.getTag().getString(KEY));
        }
        net.minecraft.util.ResourceLocation id = stack.getItem().getRegistryName();
        if (id == null || !"asteria".equals(id.getNamespace())) return ItemRarity.COMMON;
        switch (id.getPath()) {
            case "great_scythe":
            case "greatsword":
            case "great_axe":
                return ItemRarity.EPIC;
            case "katana":
            case "astral_helmet":
            case "astral_chestplate":
            case "astral_leggings":
            case "astral_boots":
                return ItemRarity.RARE;
            case "vital_relic":
            case "swift_relic":
                return ItemRarity.LEGENDARY;
            default:
                return ItemRarity.COMMON;
        }
    }
}
