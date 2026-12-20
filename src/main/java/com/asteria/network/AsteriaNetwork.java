package com.asteria.network;

import com.asteria.ASTERIA;
import com.asteria.config.AsteriaConfig;
import com.asteria.progression.PlayerProgression;
import com.asteria.progression.QuestProgress;
import com.asteria.progression.SwordMastery;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

import java.util.Optional;

public final class AsteriaNetwork {
    private static final String PROTOCOL_VERSION = "3";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ASTERIA.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );
    private static boolean registered;

    private AsteriaNetwork() {}

    public static void register() {
        if (registered) return;
        int id = 0;
        CHANNEL.registerMessage(id++, UpgradeAttributePacket.class,
                UpgradeAttributePacket::encode, UpgradeAttributePacket::decode,
                UpgradeAttributePacket::handle, Optional.of(net.minecraftforge.fml.network.NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, ProgressionSyncPacket.class,
                ProgressionSyncPacket::encode, ProgressionSyncPacket::decode,
                ProgressionSyncPacket::handle, Optional.of(net.minecraftforge.fml.network.NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id, QuestSyncPacket.class,
                QuestSyncPacket::encode, QuestSyncPacket::decode,
                QuestSyncPacket::handle, Optional.of(net.minecraftforge.fml.network.NetworkDirection.PLAY_TO_CLIENT));
        registered = true;
    }

    /** Sends an authoritative snapshot; clients never submit their own stat values. */
    public static void sync(ServerPlayerEntity player) {
        if (player == null || player.connection == null) return;
        PlayerProgression data = PlayerProgression.get(player);
        long required = data.xpToNextLevel(AsteriaConfig.BASE_XP.get(), AsteriaConfig.XP_GROWTH.get());
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ProgressionSyncPacket(
                data.getLevel(), data.getXp(), required, data.getUnspentPoints(),
                data.getStrength(), data.getVitality(), data.getDexterity(), data.getEndurance(),
                SwordMastery.get(player).getLevel(), SwordMastery.get(player).getXp(), SwordMastery.get(player).xpToNext()
        ));
    }

    /** Sends the persistent quest journal to the owning client. */
    public static void syncQuests(ServerPlayerEntity player) {
        if (player == null || player.connection == null) return;
        QuestProgress quests = QuestProgress.get(player);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new QuestSyncPacket(
                quests.getHostileKills(), quests.isCraftedGear(), quests.isDefeatedBoss(), quests.isInfusedGear()));
    }
}
