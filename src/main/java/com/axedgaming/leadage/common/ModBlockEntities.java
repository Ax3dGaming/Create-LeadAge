package com.axedgaming.leadage.common;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.blocks.entity.DiffusionStationBlockEntity;
import com.axedgaming.leadage.common.blocks.entity.RadioAnalyserBlockEntity;
import com.axedgaming.leadage.common.blocks.entity.RadioBlockEntity;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogVisual;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class ModBlockEntities {

    public static final BlockEntityEntry<RadioBlockEntity> RADIO =
            CreateLeadAge.REGISTRATE
                    .blockEntity("radio", RadioBlockEntity::new)
                    .validBlocks(ModBlocks.RADIO)
                    .register();

    public static final BlockEntityEntry<RadioAnalyserBlockEntity> RADIO_ANALYSER =
            CreateLeadAge.REGISTRATE
                    .blockEntity("radio_analyser", RadioAnalyserBlockEntity::new)
                    .validBlocks(ModBlocks.RADIO_ANALYSER)
                    .register();

    public static final BlockEntityEntry<DiffusionStationBlockEntity> DIFFUSION_STATION =
            CreateLeadAge.REGISTRATE
                    .blockEntity("diffusion_station", DiffusionStationBlockEntity::new)
                    .validBlocks(ModBlocks.DIFFUSION_STATION)
                    .register();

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

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                RADIO_ANALYSER.get(),
                (be, side) -> be.getInventory()
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                DIFFUSION_STATION.get(),
                (be, side) -> be.getInventory()
        );
    }

    public static void register() {}
}
