package com.asteria.events;

import com.asteria.config.AsteriaConfig;
import com.asteria.items.RelicItems;
import com.asteria.progression.BossRules;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.BossInfo;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.EntityLeaveWorldEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Server-side boss encounter tracking using the shared configurable health rule. */
@Mod.EventBusSubscriber(modid = "asteria")
public final class BossEncounterEvents {
    private static final double TRACK_RADIUS = 64.0D;
    private static final Map<UUID, Encounter> ENCOUNTERS = new ConcurrentHashMap<>();

    private BossEncounterEvents() {}

    @SubscribeEvent
    public static void onBossDamage(LivingDamageEvent event) {
        LivingEntity boss = event.getEntityLiving();
        if (boss.world.isRemote
                || !BossRules.isBoss(boss.getMaxHealth(), AsteriaConfig.BOSS_HEALTH_THRESHOLD.get())
                || event.getAmount() <= 0.0F) return;

        Encounter encounter = ENCOUNTERS.computeIfAbsent(boss.getUniqueID(), id -> {
            ServerBossInfo bar = new ServerBossInfo(boss.getDisplayName(),
                    BossInfo.Color.PURPLE, BossInfo.Overlay.PROGRESS);
            bar.setVisible(true);
            return new Encounter(bar, boss);
        });

        if (event.getSource().getTrueSource() instanceof ServerPlayerEntity) {
            ServerPlayerEntity attacker = (ServerPlayerEntity) event.getSource().getTrueSource();
            encounter.damage.merge(attacker.getUniqueID(), (double) event.getAmount(), Double::sum);
        }

        encounter.bar.setName(boss.getDisplayName());
        AxisAlignedBB area = boss.getBoundingBox().grow(TRACK_RADIUS);
        for (net.minecraft.entity.player.PlayerEntity player : boss.world.getPlayers()) {
            if (player instanceof ServerPlayerEntity && area.contains(player.getPositionVec())) {
                encounter.bar.addPlayer((ServerPlayerEntity) player);
            }
        }
    }

    /** Keep the boss bar limited to players currently near the encounter. */
    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) return;
        for (Encounter encounter : ENCOUNTERS.values()) {
            LivingEntity boss = encounter.boss;
            if (boss.world != event.world) continue;
            if (!boss.isAlive()) {
                if (ENCOUNTERS.remove(boss.getUniqueID(), encounter)) clearBar(encounter);
                continue;
            }
            float max = Math.max(1.0F, boss.getMaxHealth());
            encounter.bar.setPercent(Math.max(0.0F, Math.min(1.0F, boss.getHealth() / max)));
            AxisAlignedBB area = boss.getBoundingBox().grow(TRACK_RADIUS);
            Set<UUID> nearby = new HashSet<>();
            for (net.minecraft.entity.player.PlayerEntity player : event.world.getPlayers()) {
                if (player instanceof ServerPlayerEntity && area.contains(player.getPositionVec())) {
                    ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
                    nearby.add(serverPlayer.getUniqueID());
                    encounter.bar.addPlayer(serverPlayer);
                }
            }
            for (ServerPlayerEntity tracked : new ArrayList<>(encounter.bar.getPlayers())) {
                if (!nearby.contains(tracked.getUniqueID())) encounter.bar.removePlayer(tracked);
            }
        }
    }
    @SubscribeEvent
    public static void onBossDeath(LivingDeathEvent event) {
        LivingEntity boss = event.getEntityLiving();
        if (boss.world.isRemote) return;
        Encounter encounter = ENCOUNTERS.remove(boss.getUniqueID());
        if (encounter == null) return;

        double total = encounter.damage.values().stream().mapToDouble(Double::doubleValue).sum();
        if (total > 0.0D) {
            List<Map.Entry<UUID, Double>> ranking = new ArrayList<>(encounter.damage.entrySet());
            ranking.sort(Comparator.comparingDouble((Map.Entry<UUID, Double> e) -> e.getValue()).reversed());
            int limit = Math.min(5, ranking.size());
            for (int i = 0; i < limit; i++) {
                Map.Entry<UUID, Double> entry = ranking.get(i);
                net.minecraft.entity.player.PlayerEntity player = boss.world.getPlayerByUuid(entry.getKey());
                if (player instanceof ServerPlayerEntity) {
                    int percent = (int) Math.round(entry.getValue() * 100.0D / total);
                    player.sendMessage(new StringTextComponent("Урон по боссу: " + percent + "%")
                            .mergeStyle(i == 0 ? TextFormatting.GOLD : TextFormatting.GRAY),
                            player.getUniqueID());
                }
            }

            // A tracked boss has a 35% chance to reward one relic to its top contributor.
            if (boss.getRNG().nextFloat() < 0.35F && !ranking.isEmpty()) {
                net.minecraft.entity.player.PlayerEntity winner =
                        boss.world.getPlayerByUuid(ranking.get(0).getKey());
                if (winner instanceof ServerPlayerEntity) {
                    ItemStack relic = new ItemStack(boss.getRNG().nextBoolean()
                            ? RelicItems.VITAL_RELIC : RelicItems.SWIFT_RELIC);
                    ServerPlayerEntity recipient = (ServerPlayerEntity) winner;
                    if (!recipient.addItemStackToInventory(relic)) {
                        recipient.dropItem(relic, false);
                    }
                    recipient.sendMessage(new StringTextComponent("Босс оставил реликвию!")
                            .mergeStyle(TextFormatting.LIGHT_PURPLE), recipient.getUniqueID());
                }
            }
        }
        for (ServerPlayerEntity player : new ArrayList<>(encounter.bar.getPlayers())) {
            encounter.bar.removePlayer(player);
        }
        encounter.bar.setVisible(false);
    }

    @SubscribeEvent
    public static void onEntityLeaveWorld(EntityLeaveWorldEvent event) {
        if (!(event.getEntity() instanceof LivingEntity) || event.getWorld().isRemote) return;
        Encounter encounter = ENCOUNTERS.remove(event.getEntity().getUniqueID());
        if (encounter != null) clearBar(encounter);
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getPlayer().world.isRemote) return;
        UUID playerId = event.getPlayer().getUniqueID();
        for (Encounter encounter : ENCOUNTERS.values()) {
            for (ServerPlayerEntity participant : new ArrayList<>(encounter.bar.getPlayers())) {
                if (participant.getUniqueID().equals(playerId)) encounter.bar.removePlayer(participant);
            }
        }
    }

    private static void clearBar(Encounter encounter) {
        for (ServerPlayerEntity player : new ArrayList<>(encounter.bar.getPlayers())) {
            encounter.bar.removePlayer(player);
        }
        encounter.bar.setVisible(false);
    }

    private static final class Encounter {
        private final ServerBossInfo bar;
        private final LivingEntity boss;
        private final Map<UUID, Double> damage = new HashMap<>();
        private Encounter(ServerBossInfo bar, LivingEntity boss) {
            this.bar = bar;
            this.boss = boss;
        }
    }
}
