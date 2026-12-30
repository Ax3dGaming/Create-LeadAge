package com.axedgaming.leadage.common.network;

import com.axedgaming.leadage.CreateLeadAge;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SaturnismSyncPacket(int entityId, int value) implements CustomPacketPayload {

    public static final Type<SaturnismSyncPacket> TYPE =
            new Type<>(CreateLeadAge.asResource("saturnism_sync"));

    public static final StreamCodec<ByteBuf, SaturnismSyncPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SaturnismSyncPacket::entityId,
            ByteBufCodecs.VAR_INT, SaturnismSyncPacket::value,
            SaturnismSyncPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
