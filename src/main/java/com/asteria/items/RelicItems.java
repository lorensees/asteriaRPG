package com.asteria.items;

import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Small, server-validated relic item set. */
@Mod.EventBusSubscriber(modid = "asteria", bus = Mod.EventBusSubscriber.Bus.MOD)
public final class RelicItems {
    public static final Item VITAL_RELIC = new Item(new Item.Properties()
            .group(ItemGroup.MISC).maxStackSize(1));
    public static final Item SWIFT_RELIC = new Item(new Item.Properties()
            .group(ItemGroup.MISC).maxStackSize(1));

    private RelicItems() {}

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        VITAL_RELIC.setRegistryName("asteria", "vital_relic");
        SWIFT_RELIC.setRegistryName("asteria", "swift_relic");
        event.getRegistry().registerAll(VITAL_RELIC, SWIFT_RELIC);
    }
}
