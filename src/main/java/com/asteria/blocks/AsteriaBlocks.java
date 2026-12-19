package com.asteria.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Registry for ASTERIA's dedicated crafting stations. */
@Mod.EventBusSubscriber(modid = "asteria", bus = Mod.EventBusSubscriber.Bus.MOD)
public final class AsteriaBlocks {
    public static final Block RELIC_ALTAR = new Block(Block.Properties.create(Material.ROCK)
            .hardnessAndResistance(3.5F, 8.0F).setRequiresTool());

    private AsteriaBlocks() {}

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        RELIC_ALTAR.setRegistryName("asteria", "relic_altar");
        event.getRegistry().register(RELIC_ALTAR);
    }

    @SubscribeEvent
    public static void registerBlockItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(new BlockItem(RELIC_ALTAR,
                new Item.Properties().group(ItemGroup.DECORATIONS))
                .setRegistryName("asteria", "relic_altar"));
    }
}
