package com.asteria.client;

import com.asteria.config.AsteriaConfig;
import com.asteria.progression.BossRules;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.vector.Quaternion;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Small, distance-limited health/name plate shown while a creature is in combat. */
@Mod.EventBusSubscriber(modid = "asteria", value = Dist.CLIENT)
public final class LivingHealthOverlay {
    private static final double MAX_DISTANCE_SQUARED = 400.0D;
    private static final int BAR_WIDTH = 42;

    private LivingHealthOverlay() {}

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || entity instanceof PlayerEntity
                || !entity.isAlive() || entity.getHealth() <= 0.0F
                || minecraft.player.getDistanceSq(entity) > MAX_DISTANCE_SQUARED) return;

        boolean boss = BossRules.isBoss(entity.getMaxHealth(), AsteriaConfig.BOSS_HEALTH_THRESHOLD.get());
        if (!boss && entity.hurtTime <= 0 && entity.getRevengeTarget() != minecraft.player) return;

        MatrixStack matrix = event.getMatrixStack();
        matrix.push();
        matrix.translate(0.0D, entity.getHeight() + 0.45D, 0.0D);
        Quaternion rotation = minecraft.getRenderManager().getCameraOrientation();
        matrix.rotate(rotation);
        matrix.scale(-0.025F, -0.025F, 0.025F);

        String name = entity.getDisplayName().getString();
        int nameWidth = minecraft.fontRenderer.getStringWidth(name);
        int left = -BAR_WIDTH / 2;
        AbstractGui.fill(matrix, -nameWidth / 2 - 2, -13,
                nameWidth / 2 + 2, -2, 0x90000000);
        minecraft.fontRenderer.drawString(matrix, name, -nameWidth / 2.0F, -12.0F, 0xFFFFFF);

        AbstractGui.fill(matrix, left, 0, left + BAR_WIDTH, 4, 0xC0000000);
        float ratio = Math.max(0.0F, Math.min(1.0F, entity.getHealth() / entity.getMaxHealth()));
        int color = ratio > 0.6F ? 0xFF42C66B : ratio > 0.3F ? 0xFFE0B83F : 0xFFE04A45;
        AbstractGui.fill(matrix, left, 0, left + Math.round(BAR_WIDTH * ratio), 4, color);

        String hp = Math.round(entity.getHealth()) + " / " + Math.round(entity.getMaxHealth());
        int hpWidth = minecraft.fontRenderer.getStringWidth(hp);
        minecraft.fontRenderer.drawString(matrix, hp, -hpWidth / 2.0F, 5.0F, 0xFFFFFF);
        matrix.pop();
    }
}
