package com.asteria.items;

import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemTier;
import net.minecraft.item.SwordItem;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server-authoritative weapon registry. Weapon stats are intentionally bounded. */
@Mod.EventBusSubscriber(modid = "asteria", bus = Mod.EventBusSubscriber.Bus.MOD)
public final class AsteriaWeapons {
    public static final Item GREAT_SCYTHE = new SwordItem(ItemTier.DIAMOND, 3, -2.8F,
            new Item.Properties().group(ItemGroup.COMBAT).maxStackSize(1));
    public static final Item GREATSWORD = new SwordItem(ItemTier.DIAMOND, 5, -3.1F,
            new Item.Properties().group(ItemGroup.COMBAT).maxStackSize(1));
    public static final Item GREAT_AXE = new AxeItem(ItemTier.DIAMOND, 5.5F, -3.2F,
            new Item.Properties().group(ItemGroup.COMBAT).maxStackSize(1));
    public static final Item KATANA = new SwordItem(ItemTier.DIAMOND, 2, -1.7F,
            new Item.Properties().group(ItemGroup.COMBAT).maxStackSize(1));

    private AsteriaWeapons() {}

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        GREAT_SCYTHE.setRegistryName("asteria", "great_scythe");
        GREATSWORD.setRegistryName("asteria", "greatsword");
        GREAT_AXE.setRegistryName("asteria", "great_axe");
        KATANA.setRegistryName("asteria", "katana");
        event.getRegistry().registerAll(GREAT_SCYTHE, GREATSWORD, GREAT_AXE, KATANA);
    }
}
