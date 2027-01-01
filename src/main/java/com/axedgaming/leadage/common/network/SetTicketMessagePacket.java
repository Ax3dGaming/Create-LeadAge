package com.axedgaming.leadage.common.network;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.items.TicketItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SetTicketMessagePacket(
        InteractionHand hand,
        String message
) implements CustomPacketPayload {

    public static final Type<SetTicketMessagePacket> TYPE =
            new Type<>(CreateLeadAge.asResource("set_ticket_message"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetTicketMessagePacket> STREAM_CODEC =
            StreamCodec.of(
                    (buf, packet) -> {
                        buf.writeEnum(packet.hand);
                        buf.writeUtf(packet.message, TicketItem.MAX_MESSAGE_LENGTH);
                    },
                    buf -> new SetTicketMessagePacket(
                            buf.readEnum(InteractionHand.class),
                            buf.readUtf(TicketItem.MAX_MESSAGE_LENGTH)
                    )
            );

    public SetTicketMessagePacket {
        message = message == null ? "" : message;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetTicketMessagePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }

            ItemStack stack = player.getItemInHand(packet.hand);
            if (stack.getItem() instanceof TicketItem) {
                TicketItem.setMessage(stack, packet.message);
            }
        });
    }
}
