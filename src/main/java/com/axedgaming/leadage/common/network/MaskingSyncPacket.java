package com.axedgaming.leadage.common.network;

import com.axedgaming.leadage.CreateLeadAge;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record MaskingSyncPacket(int entityId, boolean masked) implements CustomPacketPayload {

    public static final Type<MaskingSyncPacket> TYPE =
            new Type<>(CreateLeadAge.asResource("masking_sync"));

    public static final StreamCodec<ByteBuf, MaskingSyncPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MaskingSyncPacket::entityId,
            ByteBufCodecs.BOOL, MaskingSyncPacket::masked,
            MaskingSyncPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
