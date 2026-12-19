package com.asteria.items;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "asteria", bus = Mod.EventBusSubscriber.Bus.MOD)
public final class AsteriaArmor {
    public static final Item HELM = armor(EquipmentSlotType.HEAD);
    public static final Item CHEST = armor(EquipmentSlotType.CHEST);
    public static final Item LEGS = armor(EquipmentSlotType.LEGS);
    public static final Item BOOTS = armor(EquipmentSlotType.FEET);
    private AsteriaArmor() {}
    private static Item armor(EquipmentSlotType slot) {
        return new ArmorItem(ArmorMaterial.DIAMOND, slot,
                new Item.Properties().group(ItemGroup.COMBAT).maxStackSize(1));
    }
    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        HELM.setRegistryName("asteria", "astral_helmet");
        CHEST.setRegistryName("asteria", "astral_chestplate");
        LEGS.setRegistryName("asteria", "astral_leggings");
        BOOTS.setRegistryName("asteria", "astral_boots");
        event.getRegistry().registerAll(HELM, CHEST, LEGS, BOOTS);
    }
}
