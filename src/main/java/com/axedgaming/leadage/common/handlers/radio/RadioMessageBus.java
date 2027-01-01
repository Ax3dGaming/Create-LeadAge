package com.axedgaming.leadage.common.handlers.radio;

import com.axedgaming.leadage.common.blocks.entity.RadioAnalyserBlockEntity;
import com.axedgaming.leadage.common.blocks.entity.RadioBlockEntity;
import com.axedgaming.leadage.common.utils.RadioConstants;
import com.axedgaming.leadage.common.utils.RadioInventoryHelper;
import com.axedgaming.leadage.common.utils.RadioTextHelper;
import com.axedgaming.leadage.common.utils.SablePositionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class RadioMessageBus {

    private RadioMessageBus() {}

    public static void broadcastPlayerRadioMessage(MinecraftServer server, ServerPlayer sender, int frequency, String message) {
        broadcastFormattedMessage(server, frequency, sender.getName().getString(), message);
    }

    public static void broadcastStationRadioMessage(MinecraftServer server, int frequency, String stationName, String message) {
        broadcastFormattedMessage(server, frequency, stationName, message);
    }

    private static void broadcastFormattedMessage(MinecraftServer server, int frequency, String senderName, String message) {
        Component formatted = RadioTextHelper.formatRadioMessage(frequency, senderName, message);

        Set<UUID> delivered = new HashSet<>();

        for (ServerPlayer target : server.getPlayerList().getPlayers()) {
            if (RadioInventoryHelper.hasReceivingRadioOnFrequency(target, frequency)) {
                target.sendSystemMessage(formatted);
                delivered.add(target.getUUID());
            }
        }

        for (ServerLevel level : server.getAllLevels()) {
            broadcastViaPlacedRadios(level, frequency, formatted, delivered);
            notifyAnalysers(level, frequency, message);
        }
    }

    private static void broadcastViaPlacedRadios(ServerLevel level, int frequency, Component formatted, Set<UUID> delivered) {
        int range = RadioConstants.getRadioBlockRange();
        List<ServerPlayer> playersInLevel = level.players();
        if (playersInLevel.isEmpty()) {
            return;
        }

        for (RadioBlockEntity radioBe : List.copyOf(RadioWorldRegistry.getRadios(level))) {
            if (radioBe.isRemoved()) {
                continue;
            }
            if (radioBe.getFrequency() != frequency) {
                continue;
            }

            BlockPos pos = radioBe.getBlockPos();
            if (!SablePositionHelper.isBlockLoaded(level, pos)) {
                continue;
            }

            // Use Sable-aware real-world distance so radios placed on Simulated/Aeronautics
            // sublevels broadcast around their live world position (to players on ground or airships).
            for (ServerPlayer nearby : playersInLevel) {
                if (delivered.contains(nearby.getUUID())) {
                    continue;
                }
                if (SablePositionHelper.isWithinRange(level, pos, nearby.position(), range)) {
                    if (delivered.add(nearby.getUUID())) {
                        nearby.sendSystemMessage(formatted);
                    }
                }
            }
        }
    }

    private static void notifyAnalysers(ServerLevel level, int frequency, String message) {
        for (RadioAnalyserBlockEntity analyser : List.copyOf(RadioWorldRegistry.getAnalysers(level))) {
            if (analyser.isRemoved()) {
                continue;
            }
            if (analyser.getFrequency() != frequency) {
                continue;
            }
            if (!SablePositionHelper.isBlockLoaded(level, analyser.getBlockPos())) {
                continue;
            }

            analyser.onRadioMessageReceived(message);
        }
    }
}
