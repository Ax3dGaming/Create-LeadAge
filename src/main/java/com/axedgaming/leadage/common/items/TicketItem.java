package com.axedgaming.leadage.common.items;

import com.axedgaming.leadage.common.ModDataComponents;
import com.axedgaming.leadage.common.network.RadioScreenBridge;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class TicketItem extends Item {

    public static final int MAX_MESSAGE_LENGTH = 120;

    public TicketItem(Properties properties) {
        super(properties);
    }

    public static String getMessage(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }
        String msg = stack.get(ModDataComponents.TICKET_MESSAGE.get());
        return msg == null ? "" : msg;
    }

    public static void setMessage(ItemStack stack, String message) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        String clean = message == null ? "" : message;
        if (clean.length() > MAX_MESSAGE_LENGTH) {
            clean = clean.substring(0, MAX_MESSAGE_LENGTH);
        }
        if (clean.isEmpty()) {
            stack.remove(ModDataComponents.TICKET_MESSAGE.get());
        } else {
            stack.set(ModDataComponents.TICKET_MESSAGE.get(), clean);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) {
            RadioScreenBridge.openTicketScreen(hand, getMessage(stack));
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String message = getMessage(stack);
        if (message.isEmpty()) {
            tooltip.add(Component.translatable("ticket.no_message").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("ticket.message", message));
        }
    }
}
