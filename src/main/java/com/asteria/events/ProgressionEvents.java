package com.asteria.events;

import com.asteria.config.AsteriaConfig;
import com.asteria.network.AsteriaNetwork;
import com.asteria.progression.PlayerProgression;
import com.asteria.progression.ProgressionAttributes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.TickEvent;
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
                || !(event.getSource().getTrueSource() instanceof ServerPlayerEntity)) return;

        ServerPlayerEntity player = (ServerPlayerEntity) event.getSource().getTrueSource();
        PlayerProgression progression = PlayerProgression.get(player);
        boolean bossKill = victim.getMaxHealth() >= 100.0F;
        long baseReward = Math.max(1L, (long) (victim.getMaxHealth() / 2.0F));
        long reward = bossKill
                ? Math.min(AsteriaConfig.BOSS_XP_CAP.get(),
                        baseReward * (long) AsteriaConfig.BOSS_XP_MULTIPLIER.get())
                : Math.min(50L, baseReward);
        int levelsGained = progression.addXp(reward, AsteriaConfig.BASE_XP.get(),
                AsteriaConfig.XP_GROWTH.get(), AsteriaConfig.MAX_LEVEL.get());
        progression.store(player);
        player.sendStatusMessage(new StringTextComponent("+" + reward + " XP" + (bossKill ? " (Boss)" : ""))
                .mergeStyle(TextFormatting.GREEN), true);
        if (levelsGained > 0) {
            player.sendStatusMessage(new StringTextComponent("Новый уровень: " + progression.getLevel())
                    .mergeStyle(TextFormatting.GOLD), false);
        }
        AsteriaNetwork.sync(player);
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntityLiving().world.isRemote) return;
        if (event.getSource().getTrueSource() instanceof PlayerEntity) {
            PlayerEntity attacker = (PlayerEntity) event.getSource().getTrueSource();
            int strength = PlayerProgression.get(attacker).getStrength();
            if (strength > 0) {
                event.setAmount(event.getAmount() * (1.0F + Math.min(0.50F, strength * 0.01F)));
            }
        }
        if (event.getEntityLiving() instanceof PlayerEntity) {
            PlayerEntity defender = (PlayerEntity) event.getEntityLiving();
            int endurance = PlayerProgression.get(defender).getEndurance();
            if (endurance > 0) {
                event.setAmount(event.getAmount() * (1.0F - Math.min(0.25F, endurance * 0.005F)));
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) return;
        ProgressionAttributes.apply(event.player, PlayerProgression.get(event.player));
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getPlayer().world.isRemote) return;
        PlayerProgression oldData = PlayerProgression.get(event.getOriginal());
        oldData.store(event.getPlayer());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        syncIfServerPlayer(event.getPlayer());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        syncIfServerPlayer(event.getPlayer());
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        syncIfServerPlayer(event.getPlayer());
    }

    private static void syncIfServerPlayer(PlayerEntity player) {
        if (player instanceof ServerPlayerEntity) {
            AsteriaNetwork.sync((ServerPlayerEntity) player);
        }
    }
}
