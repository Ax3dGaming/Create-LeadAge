package com.axedgaming.leadage.common.network;

import com.axedgaming.leadage.client.ClientPayloadHandlers;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetworking {

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToClient(
                MaskingSyncPacket.TYPE,
                MaskingSyncPacket.STREAM_CODEC,
                (packet, context) -> ClientPayloadHandlers.handleMaskingSync(packet, context)
        );

        registrar.playToClient(
                SaturnismSyncPacket.TYPE,
                SaturnismSyncPacket.STREAM_CODEC,
                (packet, context) -> ClientPayloadHandlers.handleSaturnismSync(packet, context)
        );

        registrar.playToServer(
                SetRadioFrequencyPacket.TYPE,
                SetRadioFrequencyPacket.STREAM_CODEC,
                SetRadioFrequencyPacket::handle
        );

        registrar.playToServer(
                SetDiffusionStationPacket.TYPE,
                SetDiffusionStationPacket.STREAM_CODEC,
                SetDiffusionStationPacket::handle
        );

        registrar.playToServer(
                SetTicketMessagePacket.TYPE,
                SetTicketMessagePacket.STREAM_CODEC,
                SetTicketMessagePacket::handle
        );
    }

    private ModNetworking() {}
}
