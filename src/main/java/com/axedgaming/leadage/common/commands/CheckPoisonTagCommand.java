package com.axedgaming.leadage.common.commands;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.handlers.SaturnismHandler;
import com.mojang.brigadier.Command;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = CreateLeadAge.MODID)
public class CheckPoisonTagCommand {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("checkpoison")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> run(ctx.getSource()))
        );
    }

    private static int run(CommandSourceStack source) {
        if (!(source.getEntity() instanceof Player player)) {
            source.sendFailure(Component.literal("Player only"));
            return 0;
        }

        ItemStack stack = player.getMainHandItem();
        boolean poisoned = SaturnismHandler.isLeadPoisonedFood(stack);

        source.sendSuccess(() -> Component.literal("lead_poisoned = " + poisoned), false);
        return Command.SINGLE_SUCCESS;
    }
}
