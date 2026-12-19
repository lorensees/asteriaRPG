package com.asteria.items;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.nbt.CompoundNBT;

/**
 * Small, server-owned infusion record stored on an item stack.
 * Each item can hold one infusion; no client-supplied values are trusted.
 */
public final class RelicInfusion {
    private static final String ROOT = "AsteriaRelicInfusion";
    private static final String TYPE = "Type";

    private RelicInfusion() {}

    public static boolean canInfuse(ItemStack target, ItemStack relic) {
        if (target == null || target.isEmpty() || relic == null || relic.isEmpty()
                || hasInfusion(target)) return false;
        if (relic.getItem() == RelicItems.VITAL_RELIC) {
            return target.getItem() instanceof ArmorItem;
        }
        if (relic.getItem() == RelicItems.SWIFT_RELIC) {
            return target.getItem() instanceof SwordItem;
        }
        return false;
    }

    public static boolean apply(ItemStack target, ItemStack relic) {
        if (!canInfuse(target, relic)) return false;
        String type = relic.getItem() == RelicItems.VITAL_RELIC ? "vital" : "swift";
        CompoundNBT infusion = new CompoundNBT();
        infusion.putString(TYPE, type);
        target.getOrCreateTag().put(ROOT, infusion);
        return true;
    }

    public static boolean hasInfusion(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getTag() != null
                && stack.getTag().contains(ROOT, 10);
    }

    public static boolean isVital(ItemStack stack) {
        return hasType(stack, "vital");
    }

    public static boolean isSwift(ItemStack stack) {
        return hasType(stack, "swift");
    }

    private static boolean hasType(ItemStack stack, String type) {
        if (!hasInfusion(stack)) return false;
        return type.equals(stack.getTag().getCompound(ROOT).getString(TYPE));
    }
}
