package com.axedgaming.leadage.common.network;

import com.axedgaming.leadage.LeadAge;
import com.axedgaming.leadage.common.blocks.entity.RadioAnalyserBlockEntity;
import com.axedgaming.leadage.common.blocks.entity.RadioBlockEntity;
import com.axedgaming.leadage.common.blocks.radio.RadioBlock;
import com.axedgaming.leadage.common.items.radio.IRadioFrequencyItem;
import com.axedgaming.leadage.common.utils.RadioConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SetRadioFrequencyPacket {
    private final boolean targetBlock;
    private final BlockPos pos;
    private final InteractionHand hand;
    private final int frequency;
    private final boolean allFormatting;
    private final boolean allContent;

    public SetRadioFrequencyPacket(boolean targetBlock, BlockPos pos, InteractionHand hand, int frequency) {
        this(targetBlock, pos, hand, frequency, true, true);
    }

    public SetRadioFrequencyPacket(boolean targetBlock, BlockPos pos, InteractionHand hand, int frequency,
                                   boolean allFormatting, boolean allContent) {
        this.targetBlock = targetBlock;
        this.pos = pos;
        this.hand = hand;
        this.frequency = RadioConstants.clampFrequency(frequency);
        this.allFormatting = allFormatting;
        this.allContent = allContent;
    }

    public static void encode(SetRadioFrequencyPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.targetBlock);
        buffer.writeBlockPos(packet.pos);
        buffer.writeEnum(packet.hand);
        buffer.writeInt(packet.frequency);
        buffer.writeBoolean(packet.allFormatting);
        buffer.writeBoolean(packet.allContent);
    }

    public static SetRadioFrequencyPacket decode(FriendlyByteBuf buffer) {
        return new SetRadioFrequencyPacket(
                buffer.readBoolean(),
                buffer.readBlockPos(),
                buffer.readEnum(InteractionHand.class),
                buffer.readInt(),
                buffer.readBoolean(),
                buffer.readBoolean()
        );
    }

    public static void handle(SetRadioFrequencyPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }

            if (packet.targetBlock) {
                if (!player.level().isLoaded(packet.pos)) {
                    return;
                }
                if (player.distanceToSqr(packet.pos.getX() + 0.5D, packet.pos.getY() + 0.5D, packet.pos.getZ() + 0.5D) > 64.0D) {
                    return;
                }

                if (player.level().getBlockEntity(packet.pos) instanceof RadioBlockEntity radioBe) {
                    radioBe.setFrequency(packet.frequency);
                } else if (player.level().getBlockEntity(packet.pos) instanceof RadioAnalyserBlockEntity analyserBe) {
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
        context.setPacketHandled(true);
    }
}
