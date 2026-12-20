package com.asteria.events;

import com.asteria.blocks.AsteriaBlocks;
import com.asteria.items.RelicInfusion;
import com.asteria.config.AsteriaConfig;
import com.asteria.network.AsteriaNetwork;
import com.asteria.progression.PlayerProgression;
import com.asteria.progression.QuestProgress;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server-authoritative relic altar interactions and infused item combat effects. */
@Mod.EventBusSubscriber(modid = "asteria")
public final class RelicInfusionEvents {
    private RelicInfusionEvents() {}

    @SubscribeEvent
    public static void onAltarUse(PlayerInteractEvent.RightClickBlock event) {
        if (event.getWorld().isRemote || !(event.getPlayer() instanceof ServerPlayerEntity)
                || event.getWorld().getBlockState(event.getPos()).getBlock() != AsteriaBlocks.RELIC_ALTAR
                || event.getHand() != Hand.MAIN_HAND) return;

        PlayerEntity player = event.getPlayer();
        ItemStack target = player.getHeldItemMainhand();
        ItemStack relic = player.getHeldItemOffhand();
        if (!RelicInfusion.canInfuse(target, relic)) {
            player.sendStatusMessage(new StringTextComponent(
                    "Алтарь: нужна броня с реликвией жизненной силы или меч с реликвией стремительности.")
                    .mergeStyle(TextFormatting.GRAY), true);
            event.setCancellationResult(ActionResultType.SUCCESS);
            event.setCanceled(true);
            return;
        }

        if (RelicInfusion.apply(target, relic)) {
            if (!player.isCreative()) relic.shrink(1);
            player.inventory.markDirty();
            player.sendStatusMessage(new StringTextComponent("Реликвия успешно наложена!")
                    .mergeStyle(TextFormatting.LIGHT_PURPLE), true);
            QuestProgress quests = QuestProgress.get(player);
            if (quests.recordInfusion()) {
                quests.store(player);
                PlayerProgression progression = PlayerProgression.get(player);
                progression.addXp(200, AsteriaConfig.BASE_XP.get(),
                        AsteriaConfig.XP_GROWTH.get(), AsteriaConfig.MAX_LEVEL.get());
                progression.store(player);
                player.sendMessage(new StringTextComponent("Квест выполнен: Наследие реликвии (+200 XP)"),
                        player.getUniqueID());
                AsteriaNetwork.sync((ServerPlayerEntity) player);
                AsteriaNetwork.syncQuests((ServerPlayerEntity) player);
            }
            event.setCancellationResult(ActionResultType.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onInfusedWeaponHit(LivingHurtEvent event) {
        if (event.getEntityLiving().world.isRemote
                || !(event.getSource().getTrueSource() instanceof PlayerEntity)) return;
        PlayerEntity attacker = (PlayerEntity) event.getSource().getTrueSource();
        ItemStack weapon = attacker.getHeldItemMainhand();
        if (weapon.getItem() instanceof SwordItem && RelicInfusion.isSwift(weapon)) {
            event.setAmount(event.getAmount() * 1.10F);
        }
    }

    @SubscribeEvent
    public static void onInfusedArmorHit(LivingHurtEvent event) {
        if (event.getEntityLiving().world.isRemote
                || !(event.getEntityLiving() instanceof PlayerEntity)) return;
        PlayerEntity defender = (PlayerEntity) event.getEntityLiving();
        for (ItemStack armor : defender.getArmorInventoryList()) {
            if (RelicInfusion.isVital(armor)) {
                event.setAmount(event.getAmount() * 0.90F);
                return;
            }
        }
    }
}
