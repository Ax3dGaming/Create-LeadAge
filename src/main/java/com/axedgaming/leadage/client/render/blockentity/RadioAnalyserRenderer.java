package com.axedgaming.leadage.client.render.blockentity;

import com.axedgaming.leadage.common.blocks.entity.RadioAnalyserBlockEntity;
import com.axedgaming.leadage.common.blocks.radio.RadioAnalyserBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Matrix4f;

public class RadioAnalyserRenderer implements BlockEntityRenderer<RadioAnalyserBlockEntity> {

    public RadioAnalyserRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(RadioAnalyserBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = blockEntity.getLevel();
        if (level == null) {
            return;
        }

        if (isHoveringTicketSlot(blockEntity)) {
            renderHoverCorners(poseStack, buffer);
        }

        ItemStack stack = blockEntity.getStoredTicket();
        if (!stack.isEmpty()) {
            int light = LevelRenderer.getLightColor(level, blockEntity.getBlockPos().above());

            poseStack.pushPose();
            poseStack.translate(0.5D, 1.0D, 0.5D);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.scale(0.5F, 0.5F, 0.5F);

            Minecraft.getInstance().getItemRenderer().renderStatic(
                    stack,
                    ItemDisplayContext.FIXED,
                    light,
                    packedOverlay,
                    poseStack,
                    buffer,
                    level,
                    0
            );

            poseStack.popPose();
        }
    }

    private boolean isHoveringTicketSlot(RadioAnalyserBlockEntity blockEntity) {
        Minecraft mc = Minecraft.getInstance();
        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult blockHit)) {
            return false;
        }

        BlockPos pos = blockEntity.getBlockPos();
        if (!blockHit.getBlockPos().equals(pos)) {
            return false;
        }

        return RadioAnalyserBlock.isClickOnTicketZone(pos, blockHit);
    }

    private void renderHoverCorners(PoseStack poseStack, MultiBufferSource buffer) {
        poseStack.pushPose();

        VertexConsumer consumer = buffer.getBuffer(RenderType.debugQuads());
        PoseStack.Pose pose = poseStack.last();

        float minX = 0.26F;
        float maxX = 0.74F;
        float minZ = 0.26F;
        float maxZ = 0.74F;

        float length = 0.10F;
        float thickness = 0.02F;
        float yy = 1.001F;

        float r = 1.0F;
        float g = 1.0F;
        float b = 1.0F;
        float a = 0.95F;

        addFilledQuad(pose, consumer, minX, yy, minZ, minX + length, yy, minZ + thickness, r, g, b, a);
        addFilledQuad(pose, consumer, minX, yy, minZ, minX + thickness, yy, minZ + length, r, g, b, a);

        addFilledQuad(pose, consumer, maxX - length, yy, minZ, maxX, yy, minZ + thickness, r, g, b, a);
        addFilledQuad(pose, consumer, maxX - thickness, yy, minZ, maxX, yy, minZ + length, r, g, b, a);

        addFilledQuad(pose, consumer, minX, yy, maxZ - thickness, minX + length, yy, maxZ, r, g, b, a);
        addFilledQuad(pose, consumer, minX, yy, maxZ - length, minX + thickness, yy, maxZ, r, g, b, a);

        addFilledQuad(pose, consumer, maxX - length, yy, maxZ - thickness, maxX, yy, maxZ, r, g, b, a);
        addFilledQuad(pose, consumer, maxX - thickness, yy, maxZ - length, maxX, yy, maxZ, r, g, b, a);

        poseStack.popPose();
    }

    private void addFilledQuad(PoseStack.Pose pose, VertexConsumer consumer,
                               float minX, float y1, float minZ,
                               float maxX, float y2, float maxZ,
                               float r, float g, float b, float a) {
        Matrix4f matrix = pose.pose();

        consumer.addVertex(matrix, minX, y1, minZ).setColor(r, g, b, a);
        consumer.addVertex(matrix, minX, y2, maxZ).setColor(r, g, b, a);
        consumer.addVertex(matrix, maxX, y2, maxZ).setColor(r, g, b, a);
        consumer.addVertex(matrix, maxX, y1, minZ).setColor(r, g, b, a);
    }
}
