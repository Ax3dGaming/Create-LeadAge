package com.axedgaming.leadage.common.effects;

import com.axedgaming.leadage.common.ModAttachments;
import com.axedgaming.leadage.common.network.MaskingSyncPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

public class MaskingEffect extends MobEffect {

    public MaskingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFFFFFF);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity instanceof ServerPlayer player && !player.getData(ModAttachments.MASKED)) {
            player.setData(ModAttachments.MASKED, true);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new MaskingSyncPacket(player.getId(), true));
        }
        return true;
    }
}
