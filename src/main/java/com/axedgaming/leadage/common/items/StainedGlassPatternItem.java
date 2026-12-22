package com.axedgaming.leadage.common.items;

import com.axedgaming.leadage.client.StainedGlassClientHooks;
import com.axedgaming.leadage.common.ModItems;
import com.axedgaming.leadage.common.utils.StainedGlassPattern;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StainedGlassPatternItem extends Item {

    public static final String TAG_PATTERN = "Pattern";

    public StainedGlassPatternItem(Properties properties) {
        super(properties);
    }

    public static String getPatternId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG_PATTERN)) {
            return "";
        }
        return tag.getString(TAG_PATTERN);
    }

    public static void setPatternId(ItemStack stack, String patternId) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        if (patternId == null || patternId.isEmpty()) {
            if (stack.hasTag()) {
                stack.getTag().remove(TAG_PATTERN);
            }
            return;
        }
        stack.getOrCreateTag().putString(TAG_PATTERN, patternId);
    }

    @Nullable
    public static StainedGlassPattern getPattern(ItemStack stack) {
        return StainedGlassPattern.byId(getPatternId(stack));
    }

    public static ItemStack createStack(String patternId) {
        ItemStack stack = new ItemStack(ModItems.STAINED_GLASS_PATTERN.get());
        setPatternId(stack, patternId);
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) {
            String currentId = getPatternId(stack);
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    StainedGlassClientHooks.openPatternScreen(hand, currentId));
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String id = getPatternId(stack);
        StainedGlassPattern pattern = StainedGlassPattern.byId(id);

        if (pattern != null) {
            tooltip.add(Component.translatable(pattern.getTranslationKey()).withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.translatable(pattern.getCategory().getTranslationKey()).withStyle(ChatFormatting.GRAY));
        } else if (!id.isEmpty()) {
            tooltip.add(Component.literal(id).withStyle(ChatFormatting.GOLD));
        } else {
            tooltip.add(Component.translatable("tooltip.leadage.stained_glass_pattern.empty").withStyle(ChatFormatting.GRAY));
        }
    }
}
