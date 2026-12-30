package com.axedgaming.leadage.client;

import com.axedgaming.leadage.common.ModAttachments;
import com.axedgaming.leadage.common.network.MaskingSyncPacket;
import com.axedgaming.leadage.common.network.SaturnismSyncPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientPayloadHandlers {

    public static void handleMaskingSync(MaskingSyncPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            var level = Minecraft.getInstance().level;
            if (level == null) return;

            Entity entity = level.getEntity(packet.entityId());
            if (entity instanceof Player player) {
                player.setData(ModAttachments.MASKED, packet.masked());
            }
        });
    }

    public static void handleSaturnismSync(SaturnismSyncPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            var level = Minecraft.getInstance().level;
            if (level == null) return;

            Entity entity = level.getEntity(packet.entityId());
            if (entity != null) {
                entity.getData(ModAttachments.SATURNISM).set(packet.value());
            }
        });
    }

    private ClientPayloadHandlers() {}
}
