package com.asteria.events;

import com.asteria.config.AsteriaConfig;
import com.asteria.network.AsteriaNetwork;
import com.asteria.progression.BossRules;
import com.asteria.progression.PlayerProgression;
import com.asteria.progression.ProgressionAttributes;
import com.asteria.progression.KillExperience;
import com.asteria.progression.SwordMastery;
import com.asteria.progression.QuestProgress;
import net.minecraft.item.SwordItem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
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
        boolean bossKill = BossRules.isBoss(victim.getMaxHealth(), AsteriaConfig.BOSS_HEALTH_THRESHOLD.get());
        long reward = KillExperience.calculate(victim.getMaxHealth(), bossKill,
                AsteriaConfig.BOSS_XP_MULTIPLIER.get(), AsteriaConfig.BOSS_XP_CAP.get());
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
        if (event.getAmount() > 0.0F && event.getSource().getTrueSource() instanceof ServerPlayerEntity
                && event.getSource().getTrueSource() != event.getEntityLiving()) {
            ServerPlayerEntity attacker = (ServerPlayerEntity) event.getSource().getTrueSource();
            int strength = PlayerProgression.get(attacker).getStrength();
            float damageMultiplier = 1.0F + Math.min(0.50F, strength * 0.01F);
            if (attacker.getHeldItemMainhand().getItem() instanceof SwordItem) {
                SwordMastery mastery = SwordMastery.get(attacker);
                damageMultiplier *= mastery.damageMultiplier();
                long now = attacker.world.getGameTime();
                long lastAward = attacker.getPersistentData().getLong("AsteriaSwordMasteryLastHit");
                // One mastery point per ten ticks prevents rapid-hit and multi-target farming.
                if (SwordMastery.canAwardHit(now, lastAward,
                        attacker.getPersistentData().contains("AsteriaSwordMasteryLastHit"))) {
                    int gained = mastery.awardHit();
                    mastery.store(attacker);
                    attacker.getPersistentData().putLong("AsteriaSwordMasteryLastHit", now);
                    AsteriaNetwork.sync(attacker);
                    if (gained > 0) {
                        attacker.sendStatusMessage(new StringTextComponent("Мастерство меча: " + mastery.getLevel())
                                .mergeStyle(TextFormatting.GOLD), true);
                    }
                }
            }
            if (damageMultiplier > 1.0F) event.setAmount(event.getAmount() * damageMultiplier);
        }
        if (event.getEntityLiving() instanceof PlayerEntity) {
            PlayerEntity defender = (PlayerEntity) event.getEntityLiving();
            int endurance = PlayerProgression.get(defender).getEndurance();
            if (endurance > 0) {
                event.setAmount(event.getAmount() * (1.0F - Math.min(0.25F, endurance * 0.005F)));
            }
        }
    }

    /** ASTERIA reduces the vanilla jump impulse to make early exploration deliberate. */
    @SubscribeEvent
    public static void onLivingJump(LivingJumpEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity instanceof PlayerEntity && !entity.world.isRemote) {
            entity.setMotion(entity.getMotion().mul(1.0D, 0.65D, 1.0D));
            entity.velocityChanged = true;
        }
    }

    /**
     * Attribute and off-hand relic modifiers only need recalculation when equipment changes,
     * progression is restored, or a point is spent. Avoid doing the work every server tick.
     */
    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getEntityLiving() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
            ProgressionAttributes.apply(player, PlayerProgression.get(player));
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getPlayer().world.isRemote) return;
        PlayerProgression oldData = PlayerProgression.get(event.getOriginal());
        oldData.store(event.getPlayer());
        QuestProgress.copy(event.getOriginal(), event.getPlayer());
        SwordMastery.copy(event.getOriginal(), event.getPlayer());
        ProgressionAttributes.apply(event.getPlayer(), oldData);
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
            ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
            ProgressionAttributes.apply(serverPlayer, PlayerProgression.get(serverPlayer));
            AsteriaNetwork.sync(serverPlayer);
            AsteriaNetwork.syncQuests(serverPlayer);
        }
    }
}
