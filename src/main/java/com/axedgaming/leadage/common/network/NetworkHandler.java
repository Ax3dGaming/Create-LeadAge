package com.axedgaming.leadage.common.network;

import com.axedgaming.leadage.LeadAge;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NetworkHandler {

    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(LeadAge.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static int index = 0;

    private NetworkHandler() {}

    public static void register() {
        CHANNEL.registerMessage(
                index++,
                MaskingSyncPacket.class,
                MaskingSyncPacket::encode,
                MaskingSyncPacket::decode,
                MaskingSyncPacket::handle
        );

        CHANNEL.messageBuilder(SaturnismSyncPacket.class, index++)
                .encoder(SaturnismSyncPacket::encode)
                .decoder(SaturnismSyncPacket::decode)
                .consumerMainThread(SaturnismSyncPacket::handle)
                .add();

        CHANNEL.registerMessage(
                index++,
                SetRadioFrequencyPacket.class,
                SetRadioFrequencyPacket::encode,
                SetRadioFrequencyPacket::decode,
                SetRadioFrequencyPacket::handle
        );

        CHANNEL.registerMessage(
                index++,
                SetTicketMessagePacket.class,
                SetTicketMessagePacket::encode,
                SetTicketMessagePacket::decode,
                SetTicketMessagePacket::handle
        );

        CHANNEL.registerMessage(
                index++,
                SetDiffusionStationPacket.class,
                SetDiffusionStationPacket::encode,
                SetDiffusionStationPacket::decode,
                SetDiffusionStationPacket::handle
        );

        CHANNEL.registerMessage(
                index++,
                SetStainedGlassPatternPacket.class,
                SetStainedGlassPatternPacket::encode,
                SetStainedGlassPatternPacket::decode,
                SetStainedGlassPatternPacket::handle
        );
    }

    public static void sendToTracking(Player player, Object msg) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> player), msg);
    }

    public static void sendToTrackingAndSelf(Player player, Object msg) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), msg);
    }

    public static void sendToPlayer(Player player, Object msg) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) player), msg);
    }

    public static void sendTo(ServerPlayer player, Object msg) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    public static void sendToServer(Object msg) {
        CHANNEL.sendToServer(msg);
    }
}