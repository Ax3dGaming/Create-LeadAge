package com.axedgaming.leadage.common.blocks;

import com.axedgaming.leadage.common.ModBlockEntities;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public class LaEncasedCogwheelBlock extends EncasedCogwheelBlock {

    public LaEncasedCogwheelBlock(Properties properties, boolean large, Supplier<Block> casing) {
        super(properties, large, casing);
    }

    @Override
    public BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
        return isLarge
                ? ModBlockEntities.LEAD_ENCASED_LARGE_COGWHEEL.get()
                : ModBlockEntities.LEAD_ENCASED_COGWHEEL.get();
    }
}
