package com.asteria.items;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.Items;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraftforge.common.util.Lazy;

public enum AstralArmorMaterial implements IArmorMaterial {
    ASTRAL;

    private final Lazy<Ingredient> repair = new Lazy<>(() -> Ingredient.fromItems(Items.DIAMOND));

    @Override public int getDurability(EquipmentSlotType slot) {
        int[] durability = {13, 15, 16, 11};
        return durability[slot.getIndex()] * 33;
    }
    @Override public int getDamageReductionAmount(EquipmentSlotType slot) {
        int[] reduction = {3, 8, 6, 3};
        return reduction[slot.getIndex()];
    }
    @Override public int getEnchantability() { return 18; }
    @Override public SoundEvent getSoundEvent() { return SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND; }
    @Override public Ingredient getRepairMaterial() { return repair.get(); }
    @Override public String getName() { return "asteria:astral"; }
    @Override public float getToughness() { return 2.5F; }
    @Override public float getKnockbackResistance() { return 0.05F; }
}
