package com.axedgaming.leadage.common.handlers;

import com.axedgaming.leadage.Config;
import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.ModAttachments;
import com.axedgaming.leadage.common.ModEffects;
import com.axedgaming.leadage.common.network.MaskingSyncPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = CreateLeadAge.MODID)
public class MaskingHandler {

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof Player target && event.getEntity() instanceof ServerPlayer tracker) {
            boolean masked = target.getData(ModAttachments.MASKED);
            PacketDistributor.sendToPlayer(tracker, new MaskingSyncPacket(target.getId(), masked));
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        syncMasking(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        syncMasking(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        syncMasking(event.getEntity());
    }

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getEffectInstance().is(ModEffects.MASKING)) {
            setMasked(player, true);
        }
    }

    @SubscribeEvent
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getEffectInstance() != null
                && event.getEffectInstance().is(ModEffects.MASKING)) {
            setMasked(player, false);
        }
    }

    @SubscribeEvent
    public static void onEffectRemoved(MobEffectEvent.Remove event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getEffect().is(ModEffects.MASKING)) {
            setMasked(player, false);
        }
    }

    @SubscribeEvent
    public static void onMobTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob)) return;
        if (mob.level().isClientSide) return;

        LivingEntity target = mob.getTarget();
        if (!(target instanceof Player player)) return;
        if (!player.hasEffect(ModEffects.MASKING)) return;

        double maxDistance = Config.CERUSE_AGGRO_RANGE.get();
        if (mob.distanceToSqr(player) > maxDistance * maxDistance) {
            mob.setTarget(null);
        }
    }

    private static void syncMasking(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            setMasked(serverPlayer, serverPlayer.hasEffect(ModEffects.MASKING));
        }
    }

    private static void setMasked(ServerPlayer player, boolean masked) {
        player.setData(ModAttachments.MASKED, masked);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new MaskingSyncPacket(player.getId(), masked));
    }
}
