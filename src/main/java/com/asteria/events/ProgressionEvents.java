package com.asteria.events;

import com.asteria.config.AsteriaConfig;
import com.asteria.progression.PlayerProgression;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "asteria")
public final class ProgressionEvents {
    private ProgressionEvents() {}

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntityLiving();
        if (victim.world.isRemote) return;
        if (!(event.getSource().getTrueSource() instanceof PlayerEntity)) return;
        PlayerEntity player = (PlayerEntity) event.getSource().getTrueSource();
        PlayerProgression progression = PlayerProgression.get(player);
        long reward = Math.max(1L, Math.min(50L, (long) (victim.getMaxHealth() / 2.0F)));
        progression.addXp(reward, AsteriaConfig.BASE_XP.get(),
                AsteriaConfig.XP_GROWTH.get(), AsteriaConfig.MAX_LEVEL.get());
        progression.store(player);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getPlayer().world.isRemote) return;
        PlayerProgression oldData = PlayerProgression.get(event.getOriginal());
        oldData.store(event.getPlayer());
    }
}
