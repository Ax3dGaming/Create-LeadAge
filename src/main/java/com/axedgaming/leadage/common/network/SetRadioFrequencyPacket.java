package com.axedgaming.leadage.common.network;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.blocks.entity.RadioAnalyserBlockEntity;
import com.axedgaming.leadage.common.blocks.entity.RadioBlockEntity;
import com.axedgaming.leadage.common.items.radio.IRadioFrequencyItem;
import com.axedgaming.leadage.common.utils.RadioConstants;
import com.axedgaming.leadage.common.utils.SablePositionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SetRadioFrequencyPacket(
        boolean targetBlock,
        BlockPos pos,
        InteractionHand hand,
        int frequency,
        boolean allFormatting,
        boolean allContent
) implements CustomPacketPayload {

    public static final Type<SetRadioFrequencyPacket> TYPE =
            new Type<>(CreateLeadAge.asResource("set_radio_frequency"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetRadioFrequencyPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buf, packet) -> {
                        buf.writeBoolean(packet.targetBlock);
                        buf.writeBlockPos(packet.pos);
                        buf.writeEnum(packet.hand);
                        buf.writeVarInt(packet.frequency);
                        buf.writeBoolean(packet.allFormatting);
                        buf.writeBoolean(packet.allContent);
                    },
                    buf -> new SetRadioFrequencyPacket(
                            buf.readBoolean(),
                            buf.readBlockPos(),
                            buf.readEnum(InteractionHand.class),
                            RadioConstants.clampFrequency(buf.readVarInt()),
                            buf.readBoolean(),
                            buf.readBoolean()
                    )
            );

    public SetRadioFrequencyPacket {
        frequency = RadioConstants.clampFrequency(frequency);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetRadioFrequencyPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }

            if (packet.targetBlock) {
                ServerLevel level = player.serverLevel();
                if (!SablePositionHelper.isBlockLoaded(level, packet.pos)) {
                    return;
                }
                if (!SablePositionHelper.isWithinRange(level, packet.pos, player.position(), 8.0D)) {
                    return;
                }

                if (level.getBlockEntity(packet.pos) instanceof RadioBlockEntity radioBe) {
                    radioBe.setFrequency(packet.frequency);
                } else if (level.getBlockEntity(packet.pos) instanceof RadioAnalyserBlockEntity analyserBe) {
                    analyserBe.setFrequency(packet.frequency);
                    analyserBe.setMatchingOptions(packet.allFormatting, packet.allContent);
                }
                return;
            }

            ItemStack held = player.getItemInHand(packet.hand);
            if (held.getItem() instanceof IRadioFrequencyItem frequencyItem) {
                frequencyItem.setFrequency(held, packet.frequency);
            }
        });
    }
}
