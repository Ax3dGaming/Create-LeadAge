package com.axedgaming.leadage.client.render.blockentity;

import com.axedgaming.leadage.common.blocks.StainedGlassTableBlock;
import com.axedgaming.leadage.common.blocks.entity.StainedGlassTableBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class StainedGlassTableRenderer implements BlockEntityRenderer<StainedGlassTableBlockEntity> {

    // Diagonal layout on the top face (x, z, rotationZ in degrees)
    private static final double[][] GLASS_PANE_LAYOUT = {
            {-0.21D, -0.17D, -18.0D},
            {-0.04D,  0.19D,  24.0D}
    };

    private static final double[][] LEAD_CANE_LAYOUT = {
            { 0.04D, -0.20D, -42.0D},
            {-0.26D,  0.17D,  44.0D}
    };

    // Pattern resting on the right side of the table
    private static final double PATTERN_X = 0.28D;
    private static final double PATTERN_Z = -0.02D;
    private static final float PATTERN_ROT = -8.0F;

    public StainedGlassTableRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(StainedGlassTableBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = blockEntity.getLevel();
        if (level == null) {
            return;
        }

        int light = LevelRenderer.getLightColor(level, blockEntity.getBlockPos().above());
        Direction facing = blockEntity.getBlockState().getValue(StainedGlassTableBlock.FACING);
        float yRot = getYRotation(facing);

        poseStack.pushPose();
        poseStack.translate(0.5D, 1.015D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));

        // 1. Pattern placed on the right side
        ItemStack pattern = blockEntity.getPatternStack();
        if (!pattern.isEmpty()) {
            renderFlatDiagonalItem(pattern, PATTERN_X, PATTERN_Z, PATTERN_ROT, 0.34F, light, packedOverlay, poseStack, buffer, level);
        }

        // 2. Output stained glass centered if finished
        ItemStack output = blockEntity.getOutputStack();
        if (!output.isEmpty()) {
            renderFlatDiagonalItem(output, -0.10D, 0.02D, 0.0F, 0.52F, light, packedOverlay, poseStack, buffer, level);
        } else {
            // 3. Separate glass panes and lead canes so each sits in its diagonal spot regardless of insertion order
            List<ItemStack> panes = new ArrayList<>(2);
            List<ItemStack> canes = new ArrayList<>(2);

            for (int i = 0; i < StainedGlassTableBlockEntity.INGREDIENT_SLOTS; i++) {
                ItemStack stack = blockEntity.getIngredient(i);
                if (stack.isEmpty()) continue;

                if (StainedGlassTableBlockEntity.isLeadCane(stack) && canes.size() < 2) {
                    canes.add(stack);
                } else if (panes.size() < 2) {
                    panes.add(stack);
                }
            }

            for (int i = 0; i < panes.size(); i++) {
                double[] pos = GLASS_PANE_LAYOUT[i];
                renderFlatDiagonalItem(panes.get(i), pos[0], pos[1], (float) pos[2], 0.34F, light, packedOverlay, poseStack, buffer, level);
            }

            for (int i = 0; i < canes.size(); i++) {
                double[] pos = LEAD_CANE_LAYOUT[i];
                renderFlatDiagonalItem(canes.get(i), pos[0], pos[1], (float) pos[2], 0.34F, light, packedOverlay, poseStack, buffer, level);
            }
        }

        poseStack.popPose();
    }

    private void renderFlatDiagonalItem(ItemStack stack, double x, double z, float diagonalRot, float scale,
                                        int light, int overlay, PoseStack poseStack,
                                        MultiBufferSource buffer, Level level) {
        poseStack.pushPose();
        poseStack.translate(x, 0.0D, z);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(diagonalRot));
        poseStack.scale(scale, scale, scale);

        Minecraft.getInstance().getItemRenderer().renderStatic(
                stack,
                ItemDisplayContext.FIXED,
                light,
                overlay,
                poseStack,
                buffer,
                level,
                0
        );

        poseStack.popPose();
    }

    private static float getYRotation(Direction facing) {
        return switch (facing) {
            case SOUTH -> 180.0F;
            case EAST -> -90.0F;
            case WEST -> 90.0F;
            default -> 0.0F;
        };
    }
}
