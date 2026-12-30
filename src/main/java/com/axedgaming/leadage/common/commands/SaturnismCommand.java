package com.axedgaming.leadage.common.commands;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.ModAttachments;
import com.axedgaming.leadage.common.handlers.SaturnismHandler;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = CreateLeadAge.MODID)
public class SaturnismCommand {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("saturnism")
                        .requires(cs -> cs.hasPermission(2))
                        .then(Commands.literal("get")
                                .executes(ctx -> get(ctx.getSource())))
                        .then(Commands.literal("set")
                                .then(Commands.argument("value", IntegerArgumentType.integer(0))
                                        .executes(ctx -> set(
                                                ctx.getSource(),
                                                IntegerArgumentType.getInteger(ctx, "value")
                                        ))))
        );
    }

    private static int get(CommandSourceStack source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Player only"));
            return 0;
        }

        int value = player.getData(ModAttachments.SATURNISM).get();
        source.sendSuccess(() -> Component.literal("Saturnism: " + value), false);
        return 1;
    }

    private static int set(CommandSourceStack source, int value) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Player only"));
            return 0;
        }

        SaturnismHandler.setSaturnism(player, value);
        source.sendSuccess(() -> Component.literal("Saturnism set to " + value), false);
        return 1;
    }
}
