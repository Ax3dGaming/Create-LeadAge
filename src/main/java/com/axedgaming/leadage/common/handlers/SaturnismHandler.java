package com.axedgaming.leadage.common.handlers;

import com.axedgaming.leadage.Config;
import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.ModAttachments;
import com.axedgaming.leadage.common.ModDataComponents;
import com.axedgaming.leadage.common.ModEffects;
import com.axedgaming.leadage.common.ModGameRules;
import com.axedgaming.leadage.common.ModTags;
import com.axedgaming.leadage.common.attachment.SaturnismData;
import com.axedgaming.leadage.common.network.SaturnismSyncPacket;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = CreateLeadAge.MODID)
public class SaturnismHandler {

    private static boolean hasLead(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty() && stack.is(ModTags.Items.LEAD)) return true;
        }
        for (ItemStack stack : player.getInventory().armor) {
            if (!stack.isEmpty() && stack.is(ModTags.Items.LEAD)) return true;
        }
        return !player.getOffhandItem().isEmpty() && player.getOffhandItem().is(ModTags.Items.LEAD);
    }

    public static boolean isLeadPoisonedFood(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.is(ModTags.Items.LEAD_POISONED)) return true;
        return Boolean.TRUE.equals(stack.get(ModDataComponents.LEAD_POISONED));
    }

    public static void sync(ServerPlayer player, int value) {
        PacketDistributor.sendToPlayer(player, new SaturnismSyncPacket(player.getId(), value));
    }

    public static void refreshEffect(ServerPlayer player, int value) {
        int threshold = Config.SATURNISM_EFFECT_THRESHOLD.get();

        if (value >= threshold) {
            MobEffectInstance current = player.getEffect(ModEffects.SATURNISM);
            if (current == null || current.getDuration() < 200) {
                player.addEffect(new MobEffectInstance(
                        ModEffects.SATURNISM,
                        MobEffectInstance.INFINITE_DURATION,
                        0,
                        true,
                        false,
                        true
                ));
            }
        } else {
            player.removeEffect(ModEffects.SATURNISM);
        }
    }

    public static void addSaturnism(ServerPlayer player, int amount) {
        if (amount == 0) return;
        SaturnismData data = player.getData(ModAttachments.SATURNISM);
        int before = data.get();
        data.add(amount);
        int after = data.get();
        if (after != before) {
            sync(player, after);
            refreshEffect(player, after);
        }
    }

    public static void setSaturnism(ServerPlayer player, int value) {
        SaturnismData data = player.getData(ModAttachments.SATURNISM);
        int before = data.get();
        data.set(value);
        int after = data.get();
        if (after != before) {
            sync(player, after);
            refreshEffect(player, after);
        }
    }

    private static void actionBarWake(ServerPlayer player, int value) {
        if (!player.level().getGameRules().getBoolean(ModGameRules.SATURNISM_DATA_WHEN_WAKING_UP)) return;

        int threshold = Math.max(1, Config.SATURNISM_EFFECT_THRESHOLD.get());
        Component msg;
        if (value <= 0) {
            msg = Component.translatable("message.leadage.saturnism.none");
        } else if (value < threshold * 0.25) {
            msg = Component.translatable("message.leadage.saturnism.low", value);
        } else if (value < threshold * 0.60) {
            msg = Component.translatable("message.leadage.saturnism.mid", value);
        } else {
            msg = Component.translatable("message.leadage.saturnism.high", value);
        }

        player.displayClientMessage(msg, true);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        int value = player.getData(ModAttachments.SATURNISM).get();
        sync(player, value);
        refreshEffect(player, value);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        int value = player.getData(ModAttachments.SATURNISM).get();
        sync(player, value);
        refreshEffect(player, value);
    }

    @SubscribeEvent
    public static void onPassiveTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        SaturnismData data = player.getData(ModAttachments.SATURNISM);
        int t = data.getMinuteTicks() + 1;
        if (t >= 1200) {
            t = 0;
            if (hasLead(player)) {
                addSaturnism(player, Config.SATURNISM_PASSIVE.get());
            }
        }
        data.setMinuteTicks(t);
    }

    @SubscribeEvent
    public static void onCraft(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        var inv = event.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && s.is(ModTags.Items.LEAD)) {
                addSaturnism(player, Config.SATURNISM_CRAFT.get());
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onSmelt(PlayerEvent.ItemSmeltedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        ItemStack smelted = event.getSmelting();
        if (!smelted.isEmpty() && smelted.is(ModTags.Items.LEAD)) {
            addSaturnism(player, Config.SATURNISM_CRAFT.get());
        }
    }

    @SubscribeEvent
    public static void onEat(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        ItemStack eaten = event.getItem();
        if (!eaten.has(DataComponents.FOOD)) return;

        boolean offhandLead = !player.getOffhandItem().isEmpty() && player.getOffhandItem().is(ModTags.Items.LEAD);

        if (isLeadPoisonedFood(eaten) || offhandLead) {
            addSaturnism(player, Config.SATURNISM_FOOD.get());
        }
    }

    @SubscribeEvent
    public static void onWake(PlayerWakeUpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // Only apply sleep recovery when actually sleeping through the night
        if (event.wakeImmediately() || event.updateLevel()) return;

        int current = player.getData(ModAttachments.SATURNISM).get();
        if (current <= 0) {
            actionBarWake(player, 0);
            return;
        }

        int reduction = hasLead(player)
                ? Config.SATURNISM_SLEEP_WITH_LEAD.get()
                : Config.SATURNISM_SLEEP.get();

        int next = Math.max(0, current - reduction);
        if (next != current) {
            setSaturnism(player, next);
        }

        actionBarWake(player, next);
    }
}
