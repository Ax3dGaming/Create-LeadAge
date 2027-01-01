package com.axedgaming.leadage.common.handlers.radio.diffusion;

import com.axedgaming.leadage.common.utils.SablePositionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record DiffusionContext(Level level, BlockPos pos, ItemStack stack) {

    /**
     * Returns the live real-world block coordinates of the Diffusion Station,
     * projecting out of any Sable / Simulated / Aeronautics sublevel.
     */
    public BlockPos worldBlockPos() {
        return SablePositionHelper.toWorldBlockPos(level, pos);
    }

    /**
     * Returns the live real-world exact coordinates of the Diffusion Station.
     */
    public Vec3 worldPos() {
        return SablePositionHelper.toWorldPos(level, pos);
    }
}
