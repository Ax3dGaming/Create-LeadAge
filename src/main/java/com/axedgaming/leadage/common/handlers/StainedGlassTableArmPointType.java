package com.axedgaming.leadage.common.handlers;

import com.axedgaming.leadage.LeadAge;
import com.axedgaming.leadage.common.ModBlocks;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class StainedGlassTableArmPointType extends ArmInteractionPointType {

    public static void register() {
        Registry.register(
                CreateBuiltInRegistries.ARM_INTERACTION_POINT_TYPE,
                LeadAge.asResource("stained_glass_table"),
                new StainedGlassTableArmPointType()
        );
    }

    @Override
    public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
        return state.is(ModBlocks.STAINED_GLASS_TABLE.get());
    }

    @Override
    public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
        return new StainedGlassTableArmPoint(this, level, pos, state);
    }

    public static class StainedGlassTableArmPoint extends ArmInteractionPoint {
        public StainedGlassTableArmPoint(ArmInteractionPointType type, Level level, BlockPos pos, BlockState state) {
            super(type, level, pos, state);
        }

        @Override
        protected Vec3 getInteractionPositionVector() {
            return new Vec3(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        }
    }
}
