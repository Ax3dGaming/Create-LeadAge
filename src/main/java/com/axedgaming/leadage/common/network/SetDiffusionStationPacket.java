package com.axedgaming.leadage.common.network;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.blocks.entity.DiffusionStationBlockEntity;
import com.axedgaming.leadage.common.handlers.radio.diffusion.DiffusionAction;
import com.axedgaming.leadage.common.utils.RadioConstants;
import com.axedgaming.leadage.common.utils.SablePositionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record SetDiffusionStationPacket(
        BlockPos pos,
        int frequency,
        List<DiffusionAction> actions
) implements CustomPacketPayload {

    public static final Type<SetDiffusionStationPacket> TYPE =
            new Type<>(CreateLeadAge.asResource("set_diffusion_station"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetDiffusionStationPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buf, packet) -> {
                        buf.writeBlockPos(packet.pos);
                        buf.writeVarInt(packet.frequency);
                        int count = Math.min(packet.actions.size(), DiffusionStationBlockEntity.MAX_ACTIONS);
                        buf.writeVarInt(count);
                        for (int i = 0; i < count; i++) {
                            packet.actions.get(i).writeToBuffer(buf);
                        }
                    },
                    buf -> {
                        BlockPos pos = buf.readBlockPos();
                        int freq = RadioConstants.clampFrequency(buf.readVarInt());
                        int count = Math.max(0, Math.min(buf.readVarInt(), DiffusionStationBlockEntity.MAX_ACTIONS));
                        List<DiffusionAction> list = new ArrayList<>(count);
                        for (int i = 0; i < count; i++) {
                            list.add(DiffusionAction.readFromBuffer(buf));
                        }
                        return new SetDiffusionStationPacket(pos, freq, list);
                    }
            );

    public SetDiffusionStationPacket {
        frequency = RadioConstants.clampFrequency(frequency);
        actions = actions != null ? List.copyOf(actions) : List.of();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetDiffusionStationPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }

            ServerLevel level = player.serverLevel();
            if (!SablePositionHelper.isBlockLoaded(level, packet.pos)) {
                return;
            }
            if (!SablePositionHelper.isWithinRange(level, packet.pos, player.position(), 8.0D)) {
                return;
            }

            if (level.getBlockEntity(packet.pos) instanceof DiffusionStationBlockEntity be) {
                be.applySettings(packet.frequency, packet.actions);
            }
        });
    }
}
