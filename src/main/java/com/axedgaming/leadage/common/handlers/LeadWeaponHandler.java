package com.axedgaming.leadage.common.handlers;

import com.axedgaming.leadage.Config;
import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.ModTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = CreateLeadAge.MODID)
public class LeadWeaponHandler {

    @SubscribeEvent
    public static void onHit(LivingDamageEvent.Post event) {
        Entity src = event.getSource().getEntity();
        if (!(src instanceof Player attacker)) return;

        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;

        if (!attacker.getMainHandItem().is(ModTags.Items.LEAD_TOOLS)) return;

        RandomSource rand = attacker.getRandom();

        if (target instanceof ServerPlayer sp) {
            SaturnismHandler.addSaturnism(sp, Config.SATURNISM_HIT.get());
        }

        float nauseaChance = Config.LEAD_NAUSEA_CHANCE.get() / 100.0F;
        if (rand.nextFloat() < nauseaChance) {
            target.addEffect(new MobEffectInstance(
                    MobEffects.CONFUSION,
                    20 * Config.LEAD_NAUSEA_DURATION.get(),
                    0
            ));
        }

        float poisonChance = Config.LEAD_POISON_CHANCE.get() / 100.0F;
        if (rand.nextFloat() < poisonChance) {
            target.addEffect(new MobEffectInstance(
                    MobEffects.POISON,
                    20 * Config.LEAD_POISON_DURATION.get(),
                    0
            ));
        }
    }
}
