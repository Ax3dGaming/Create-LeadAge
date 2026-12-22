package com.axedgaming.leadage.common.network;

import com.axedgaming.leadage.common.items.StainedGlassPatternItem;
import com.axedgaming.leadage.common.utils.StainedGlassPattern;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SetStainedGlassPatternPacket {

    private final InteractionHand hand;
    private final String patternId;

    public SetStainedGlassPatternPacket(InteractionHand hand, String patternId) {
        this.hand = hand;
        this.patternId = patternId == null ? "" : patternId;
    }

    public static void encode(SetStainedGlassPatternPacket packet, FriendlyByteBuf buf) {
        buf.writeEnum(packet.hand);
        buf.writeUtf(packet.patternId, 64);
    }

    public static SetStainedGlassPatternPacket decode(FriendlyByteBuf buf) {
        return new SetStainedGlassPatternPacket(
                buf.readEnum(InteractionHand.class),
                buf.readUtf(64)
        );
    }

    public static void handle(SetStainedGlassPatternPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }

            ItemStack held = player.getItemInHand(packet.hand);
            if (!(held.getItem() instanceof StainedGlassPatternItem)) {
                return;
            }

            if (packet.patternId.isEmpty() || StainedGlassPattern.byId(packet.patternId) != null) {
                StainedGlassPatternItem.setPatternId(held, packet.patternId);
            }
        });
        context.setPacketHandled(true);
    }
}
