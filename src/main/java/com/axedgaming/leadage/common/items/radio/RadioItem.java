package com.axedgaming.leadage.common.items.radio;

import com.axedgaming.leadage.common.blocks.entity.RadioBlockEntity;
import com.axedgaming.leadage.common.network.RadioScreenBridge;
import com.axedgaming.leadage.common.utils.RadioChannelHelper;
import com.axedgaming.leadage.common.utils.RadioConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RadioItem extends BlockItem implements IRadioFrequencyItem {

    public RadioItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, @Nullable Player player, ItemStack stack, BlockState state) {
        boolean result = super.updateCustomBlockEntityTag(pos, level, player, stack, state);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof RadioBlockEntity radioBe) {
            radioBe.setFrequency(getFrequency(stack));
        }
        return result;
    }

    @Override
    public boolean canTransmit(ItemStack stack) {
        return true;
    }

    public static boolean isLookingAtBlock(Player player) {
        HitResult hit = player.pick(player.blockInteractionRange(), 0.0F, false);
        return hit.getType() == HitResult.Type.BLOCK;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (isLookingAtBlock(player)) {
            return InteractionResultHolder.pass(stack);
        }

        if (!level.isClientSide && player.isShiftKeyDown()) {
            int next = getFrequency(stack) + 1;
            if (next > RadioConstants.MAX_FREQUENCY) {
                next = RadioConstants.MIN_FREQUENCY;
            }
            setFrequency(stack, next);
            player.displayClientMessage(
                    Component.translatable("utils.leadage.radio.set", RadioChannelHelper.formatFrequency(next)),
                    true
            );
        }

        if (level.isClientSide && !player.isShiftKeyDown()) {
            int freq = RadioChannelHelper.getFrequency(stack);
            RadioScreenBridge.openItemFrequencyScreen(hand, freq, stack.copy());
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("utils.leadage.frequency", RadioChannelHelper.formatFrequency(getFrequency(stack)))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("utils.leadage.send").withStyle(ChatFormatting.GRAY));
    }
}
