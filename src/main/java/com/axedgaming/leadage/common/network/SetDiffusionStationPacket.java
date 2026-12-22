package com.axedgaming.leadage.common.network;

import com.axedgaming.leadage.common.blocks.entity.DiffusionStationBlockEntity;
import com.axedgaming.leadage.common.handlers.radio.diffusion.DiffusionAction;
import com.axedgaming.leadage.common.utils.RadioConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class SetDiffusionStationPacket {

    private final BlockPos pos;
    private final int frequency;
    private final List<DiffusionAction> actions;

    public SetDiffusionStationPacket(BlockPos pos, int frequency, List<DiffusionAction> actions) {
        this.pos = pos;
        this.frequency = RadioConstants.clampFrequency(frequency);
        this.actions = actions != null ? actions : List.of();
    }

    public static void encode(SetDiffusionStationPacket packet, FriendlyByteBuf buf) {
        buf.writeBlockPos(packet.pos);
        buf.writeInt(packet.frequency);

        int count = Math.min(packet.actions.size(), DiffusionStationBlockEntity.MAX_ACTIONS);
        buf.writeVarInt(count);
        for (int i = 0; i < count; i++) {
            packet.actions.get(i).writeToBuffer(buf);
        }
    }

    public static SetDiffusionStationPacket decode(FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        int frequency = buf.readInt();
        int count = Math.min(buf.readVarInt(), DiffusionStationBlockEntity.MAX_ACTIONS);

        List<DiffusionAction> actions = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            actions.add(DiffusionAction.readFromBuffer(buf));
        }

        return new SetDiffusionStationPacket(pos, frequency, actions);
    }

    public static void handle(SetDiffusionStationPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }

            if (!player.level().isLoaded(packet.pos)) {
                return;
            }

            if (player.distanceToSqr(packet.pos.getX() + 0.5D, packet.pos.getY() + 0.5D, packet.pos.getZ() + 0.5D) > 64.0D) {
                return;
            }

            if (player.level().getBlockEntity(packet.pos) instanceof DiffusionStationBlockEntity be) {
                be.applySettings(packet.frequency, packet.actions);
            }
        });
        context.setPacketHandled(true);
    }
}
