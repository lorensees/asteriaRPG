package com.asteria.network;

import com.asteria.progression.PlayerProgression;
import com.asteria.progression.ProgressionAttributes;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public final class UpgradeAttributePacket {
    private final int attributeId;

    public UpgradeAttributePacket(int attributeId) {
        this.attributeId = attributeId;
    }

    public static void encode(UpgradeAttributePacket packet, PacketBuffer buffer) {
        buffer.writeByte(packet.attributeId);
    }

    public static UpgradeAttributePacket decode(PacketBuffer buffer) {
        return new UpgradeAttributePacket(buffer.readUnsignedByte());
    }

    public static void handle(UpgradeAttributePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayerEntity player = context.getSender();
            if (player == null) return;

            // Only an enum index crosses the network. The server owns all values and validation.
            if (packet.attributeId >= 0 && packet.attributeId < PlayerProgression.Attribute.values().length) {
                PlayerProgression progression = PlayerProgression.get(player);
                if (progression.upgradeAttribute(PlayerProgression.Attribute.values()[packet.attributeId])) {
                    progression.store(player);
                    ProgressionAttributes.apply(player, progression);
                }
            }
            AsteriaNetwork.sync(player);
        });
        context.setPacketHandled(true);
    }
}
