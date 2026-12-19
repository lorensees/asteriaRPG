package com.asteria.client;

import com.asteria.items.ItemRarity;
import com.asteria.items.ItemRarityData;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Adds a localized, color-coded rarity line to item tooltips. */
@Mod.EventBusSubscriber(modid = "asteria", value = Dist.CLIENT)
public final class ItemRarityTooltip {
    private ItemRarityTooltip() {}

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemRarity rarity = ItemRarityData.get(event.getItemStack());
        if (rarity == ItemRarity.COMMON) return;
        event.getToolTip().add(1, new StringTextComponent("")
                .appendSibling(new TranslationTextComponent("rarity.asteria.label"))
                .appendString(": ")
                .appendSibling(new TranslationTextComponent("rarity.asteria." + rarity.getKey())
                        .mergeStyle(rarity.getColor())));
    }
}
