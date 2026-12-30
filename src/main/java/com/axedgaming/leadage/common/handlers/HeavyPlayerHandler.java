package com.axedgaming.leadage.common.handlers;

import com.axedgaming.leadage.Config;
import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.items.DivingWeightItem;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = CreateLeadAge.MODID)
public class HeavyPlayerHandler {

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (shouldIgnore(player)) return;

        int maxWeight = Config.MAX_DIVING_WEIGHT.get();
        double minJump = Config.MIN_JUMP_VELOCITY.get();

        int weight = countWeights(player, maxWeight);
        if (weight <= 0) return;

        float factor = Mth.clamp(1.0F - (weight / (float) maxWeight), 0.05F, 1.0F);

        Vec3 motion = player.getDeltaMovement();
        double newY = Math.max(motion.y * factor, minJump);
        player.setDeltaMovement(motion.x, newY, motion.z);
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!player.isInWater()) return;
        if (shouldIgnore(player)) return;

        int maxWeight = Config.MAX_DIVING_WEIGHT.get();
        int weight = countWeights(player, maxWeight);
        if (weight <= 0) return;

        Vec3 motion = player.getDeltaMovement();
        player.setDeltaMovement(
                motion.x,
                motion.y - (0.06 * weight / maxWeight),
                motion.z
        );
    }

    private static boolean shouldIgnore(Player player) {
        return player.isSpectator() || (Config.DIVING_WEIGHT_IGNORE_CREATIVE.get() && player.isCreative());
    }

    private static int countWeights(Player player, int maxWeight) {
        int count = 0;

        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof DivingWeightItem) {
                count += stack.getCount();
            }
        }
        ItemStack offhand = player.getOffhandItem();
        if (offhand.getItem() instanceof DivingWeightItem) {
            count += offhand.getCount();
        }

        return Math.min(count, maxWeight);
    }
}
