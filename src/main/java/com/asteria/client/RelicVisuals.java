package com.asteria.client;

import com.asteria.items.RelicItems;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "asteria", value = Dist.CLIENT)
public final class RelicVisuals {
    private RelicVisuals() {}
    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Post event) {
        PlayerEntity player = event.getPlayer();
        if (player.isInvisible()) return;
        ItemStack relic = player.getHeldItemOffhand();
        if (relic.isEmpty() || (relic.getItem() != RelicItems.VITAL_RELIC
                && relic.getItem() != RelicItems.SWIFT_RELIC)) return;
        MatrixStack matrix = event.getMatrixStack();
        matrix.push();
        matrix.translate(0.0D, 1.05D, 0.19D);
        matrix.scale(0.32F, 0.32F, 0.32F);
        Minecraft.getInstance().getItemRenderer().renderItem(relic,
                ItemCameraTransforms.TransformType.FIXED,
                event.getLight(), OverlayTexture.NO_OVERLAY, matrix, event.getBuffers());
        matrix.pop();
    }
}
