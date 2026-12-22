package com.axedgaming.leadage.common.handlers.radio;

import com.axedgaming.leadage.common.blocks.entity.RadioAnalyserBlockEntity;
import com.axedgaming.leadage.common.blocks.entity.RadioBlockEntity;
import com.axedgaming.leadage.common.utils.RadioConstants;
import com.axedgaming.leadage.common.utils.RadioInventoryHelper;
import com.axedgaming.leadage.common.utils.RadioTextHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class RadioMessageBus {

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

        for (RadioBlockEntity radioBe : List.copyOf(RadioWorldRegistry.getRadios(level))) {

            if (radioBe.isRemoved()) continue;
            if (radioBe.getFrequency() != frequency) continue;

            BlockPos pos = radioBe.getBlockPos();
            if (!level.isLoaded(pos)) continue;

            AABB area = new AABB(pos).inflate(range);

            for (ServerPlayer nearby : level.getEntitiesOfClass(ServerPlayer.class, area)) {
                if (delivered.add(nearby.getUUID())) {
                    nearby.sendSystemMessage(formatted);
                }
            }
        }
    }

    private static void notifyAnalysers(ServerLevel level, int frequency, String message) {

        for (RadioAnalyserBlockEntity analyser : List.copyOf(RadioWorldRegistry.getAnalysers(level))) {

            if (analyser.isRemoved()) continue;
            if (analyser.getFrequency() != frequency) continue;
            if (!level.isLoaded(analyser.getBlockPos())) continue;

            analyser.onRadioMessageReceived(message);
        }
    }
}