package com.axedgaming.leadage.common;

import com.axedgaming.leadage.CreateLeadAge;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogVisual;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

public class ModBlockEntities {

    public static final BlockEntityEntry<FluidPipeBlockEntity> LEAD_ENCASED_FLUID_PIPE =
            CreateLeadAge.REGISTRATE
                    .blockEntity("lead_encased_fluid_pipe", FluidPipeBlockEntity::new)
                    .validBlocks(ModBlocks.LEAD_ENCASED_FLUID_PIPE)
                    .register();

    public static final BlockEntityEntry<KineticBlockEntity> LEAD_ENCASED_SHAFT =
            CreateLeadAge.REGISTRATE
                    .blockEntity("lead_encased_shaft", KineticBlockEntity::new)
                    .visual(() -> SingleAxisRotatingVisual::shaft, false)
                    .validBlocks(ModBlocks.LEAD_ENCASED_SHAFT)
                    .renderer(() -> ShaftRenderer::new)
                    .register();

    public static final BlockEntityEntry<SimpleKineticBlockEntity> LEAD_ENCASED_COGWHEEL =
            CreateLeadAge.REGISTRATE
                    .blockEntity("lead_encased_cogwheel", SimpleKineticBlockEntity::new)
                    .visual(() -> EncasedCogVisual::small, false)
                    .validBlocks(ModBlocks.LEAD_ENCASED_COGWHEEL)
                    .renderer(() -> EncasedCogRenderer::small)
                    .register();

    public static final BlockEntityEntry<SimpleKineticBlockEntity> LEAD_ENCASED_LARGE_COGWHEEL =
            CreateLeadAge.REGISTRATE
                    .blockEntity("lead_encased_large_cogwheel", SimpleKineticBlockEntity::new)
                    .visual(() -> EncasedCogVisual::large, false)
                    .validBlocks(ModBlocks.LEAD_ENCASED_LARGE_COGWHEEL)
                    .renderer(() -> EncasedCogRenderer::large)
                    .register();

    public static void register() {}
}
