package com.asteria.events;

import com.asteria.ASTERIA;
import com.asteria.config.AsteriaConfig;
import com.asteria.items.AsteriaArmor;
import com.asteria.items.AsteriaWeapons;
import com.asteria.blocks.AsteriaBlocks;
import com.asteria.network.AsteriaNetwork;
import com.asteria.progression.BossRules;
import com.asteria.progression.PlayerProgression;
import com.asteria.progression.QuestProgress;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server-authoritative quest triggers. Progress is persisted in player NBT. */
@Mod.EventBusSubscriber(modid = ASTERIA.MOD_ID)
public final class QuestEvents {
    private QuestEvents() {}

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntityLiving();
        if (victim.world.isRemote || !(event.getSource().getTrueSource() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getSource().getTrueSource();
        QuestProgress quests = QuestProgress.get(player);
        boolean changed = false;

        if (victim instanceof MonsterEntity) {
            boolean counterChanged = quests.recordHostileKill();
            if (counterChanged && quests.getHostileKills() == 10) {
                reward(player, 100, "Квест выполнен: Охотник на чудовищ");
            }
            changed |= counterChanged;
        }

        if (BossRules.isBoss(victim.getMaxHealth(), AsteriaConfig.BOSS_HEALTH_THRESHOLD.get())
                && quests.recordBossKill()) {
            reward(player, 300, "Квест выполнен: Падение титана");
            changed = true;
        }

        if (changed) {
            quests.store(player);
            AsteriaNetwork.syncQuests(player);
        }
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) return;
        Item item = event.getCrafting().getItem();
        if (item != AsteriaWeapons.GREAT_SCYTHE && item != AsteriaWeapons.GREATSWORD
                && item != AsteriaWeapons.GREAT_AXE && item != AsteriaWeapons.KATANA
                && item != AsteriaArmor.HELM && item != AsteriaArmor.CHEST
                && item != AsteriaArmor.LEGS && item != AsteriaArmor.BOOTS
                && item != Item.getItemFromBlock(AsteriaBlocks.RELIC_ALTAR)) return;

        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        QuestProgress quests = QuestProgress.get(player);
        if (quests.recordCraft()) {
            quests.store(player);
            reward(player, 150, "Квест выполнен: Первое творение");
            AsteriaNetwork.syncQuests(player);
        }
    }

    private static void reward(ServerPlayerEntity player, int xp, String message) {
        PlayerProgression progression = PlayerProgression.get(player);
        progression.addXp(xp, AsteriaConfig.BASE_XP.get(),
                AsteriaConfig.XP_GROWTH.get(), AsteriaConfig.MAX_LEVEL.get());
        progression.store(player);
        player.sendMessage(new net.minecraft.util.text.StringTextComponent(message
                + " (+" + xp + " XP)"), player.getUniqueID());
        AsteriaNetwork.sync(player);
    }
}
