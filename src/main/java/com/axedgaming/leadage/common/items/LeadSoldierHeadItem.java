package com.axedgaming.leadage.common.items;

import com.axedgaming.leadage.client.ClientShiftHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.List;

public class LeadSoldierHeadItem extends BlockItem {

    public LeadSoldierHeadItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (FMLEnvironment.dist != Dist.CLIENT || !ClientShiftHelper.hasShiftDown()) {
            tooltip.add(Component.translatable("tooltip.leadage.hint"));
            return;
        }

        tooltip.add(Component.translatable("tooltip.leadage.hint_pressed"));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.leadage.soldier_head.summary"));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.leadage.soldier_head.place"));
    }
}
