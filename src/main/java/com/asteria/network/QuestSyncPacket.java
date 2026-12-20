package com.asteria.network;

import com.asteria.client.ClientProgressionState;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;
import java.util.function.Supplier;

/** Server-to-client snapshot of persistent quest journal progress. */
public final class QuestSyncPacket {
    private final int hostileKills;
    private final boolean craftedGear;
    private final boolean defeatedBoss;
    private final boolean infusedGear;

    public QuestSyncPacket(int hostileKills, boolean craftedGear, boolean defeatedBoss, boolean infusedGear) {
        this.hostileKills = hostileKills;
        this.craftedGear = craftedGear;
        this.defeatedBoss = defeatedBoss;
        this.infusedGear = infusedGear;
    }

    public static void encode(QuestSyncPacket packet, PacketBuffer buffer) {
        buffer.writeVarInt(packet.hostileKills);
        buffer.writeBoolean(packet.craftedGear);
        buffer.writeBoolean(packet.defeatedBoss);
        buffer.writeBoolean(packet.infusedGear);
    }

    public static QuestSyncPacket decode(PacketBuffer buffer) {
        return new QuestSyncPacket(buffer.readVarInt(), buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean());
    }

    public static void handle(QuestSyncPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientProgressionState.updateQuests(packet.hostileKills,
                        packet.craftedGear, packet.defeatedBoss, packet.infusedGear)));
        context.setPacketHandled(true);
    }
}
