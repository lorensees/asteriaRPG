package com.asteria.events;

import com.asteria.config.AsteriaConfig;
import com.asteria.progression.PlayerProgression;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "asteria")
public final class ProgressionEvents {
    private ProgressionEvents() {}

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntityLiving();
        if (victim.world.isRemote || victim instanceof PlayerEntity
                || !(event.getSource().getTrueSource() instanceof PlayerEntity)) return;
        PlayerEntity player = (PlayerEntity) event.getSource().getTrueSource();
        PlayerProgression progression = PlayerProgression.get(player);
        long reward = Math.max(1L, Math.min(50L, (long) (victim.getMaxHealth() / 2.0F)));
        progression.addXp(reward, AsteriaConfig.BASE_XP.get(),
                AsteriaConfig.XP_GROWTH.get(), AsteriaConfig.MAX_LEVEL.get());
        progression.store(player);
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntityLiving().world.isRemote) return;
        if (event.getSource().getTrueSource() instanceof PlayerEntity) {
            PlayerEntity attacker = (PlayerEntity) event.getSource().getTrueSource();
            int strength = PlayerProgression.get(attacker).getStrength();
            if (strength > 0) event.setAmount(event.getAmount() * (1.0F + Math.min(0.50F, strength * 0.01F)));
        }
        if (event.getEntityLiving() instanceof PlayerEntity) {
            PlayerEntity defender = (PlayerEntity) event.getEntityLiving();
            int endurance = PlayerProgression.get(defender).getEndurance();
            if (endurance > 0) event.setAmount(event.getAmount() * (1.0F - Math.min(0.25F, endurance * 0.005F)));
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getPlayer().world.isRemote) return;
        PlayerProgression oldData = PlayerProgression.get(event.getOriginal());
        oldData.store(event.getPlayer());
    }
}
