package com.asteria.network;

import com.asteria.client.ClientProgressionState;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public final class ProgressionSyncPacket {
    private final int level;
    private final long xp;
    private final long xpToNext;
    private final int points;
    private final int strength;
    private final int vitality;
    private final int dexterity;
    private final int endurance;

    public ProgressionSyncPacket(int level, long xp, long xpToNext, int points,
                                 int strength, int vitality, int dexterity, int endurance) {
        this.level = level;
        this.xp = xp;
        this.xpToNext = xpToNext;
        this.points = points;
        this.strength = strength;
        this.vitality = vitality;
        this.dexterity = dexterity;
        this.endurance = endurance;
    }

    public static void encode(ProgressionSyncPacket packet, PacketBuffer buffer) {
        buffer.writeVarInt(packet.level);
        buffer.writeVarLong(packet.xp);
        buffer.writeVarLong(packet.xpToNext);
        buffer.writeVarInt(packet.points);
        buffer.writeVarInt(packet.strength);
        buffer.writeVarInt(packet.vitality);
        buffer.writeVarInt(packet.dexterity);
        buffer.writeVarInt(packet.endurance);
    }

    public static ProgressionSyncPacket decode(PacketBuffer buffer) {
        return new ProgressionSyncPacket(
                buffer.readVarInt(), buffer.readVarLong(), buffer.readVarLong(), buffer.readVarInt(),
                buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt()
        );
    }

    public static void handle(ProgressionSyncPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientProgressionState.update(packet.level, packet.xp, packet.xpToNext, packet.points,
                        packet.strength, packet.vitality, packet.dexterity, packet.endurance)));
        context.setPacketHandled(true);
    }
}
