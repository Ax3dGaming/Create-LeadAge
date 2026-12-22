package com.axedgaming.leadage.common;

import com.axedgaming.leadage.LeadAge;
import com.axedgaming.leadage.common.blocks.entity.DiffusionStationBlockEntity;
import com.axedgaming.leadage.common.blocks.entity.RadioAnalyserBlockEntity;
import com.axedgaming.leadage.common.blocks.entity.RadioBlockEntity;
import com.axedgaming.leadage.common.blocks.entity.StainedGlassTableBlockEntity;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogVisual;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "leadage");

    public static final RegistryObject<BlockEntityType<RadioBlockEntity>> RADIO_BE = BLOCK_ENTITIES.register("radio",
            () -> BlockEntityType.Builder.of(RadioBlockEntity::new, ModBlocks.RADIO.get()).build(null));

    public static final RegistryObject<BlockEntityType<RadioAnalyserBlockEntity>> RADIO_ANALYSER_BE = BLOCK_ENTITIES.register("radio_analyser",
            () -> BlockEntityType.Builder.of(RadioAnalyserBlockEntity::new, ModBlocks.RADIO_ANALYSER.get()).build(null));

    public static final RegistryObject<BlockEntityType<DiffusionStationBlockEntity>> DIFFUSION_STATION_BE = BLOCK_ENTITIES.register("diffusion_station",
            () -> BlockEntityType.Builder.of((pos, state) -> new DiffusionStationBlockEntity(ModBlockEntities.DIFFUSION_STATION_BE.get(), pos, state),
                    ModBlocks.DIFFUSION_STATION.get()).build(null));

    public static final RegistryObject<BlockEntityType<StainedGlassTableBlockEntity>> STAINED_GLASS_TABLE_BE = BLOCK_ENTITIES.register("stained_glass_table",
            () -> BlockEntityType.Builder.of(StainedGlassTableBlockEntity::new, ModBlocks.STAINED_GLASS_TABLE.get()).build(null));

    public static final BlockEntityEntry<FluidPipeBlockEntity> LEAD_ENCASED_FLUID_PIPE =
            LeadAge.REGISTRATE
                    .blockEntity("lead_encased_fluid_pipe", FluidPipeBlockEntity::new)
                    .validBlocks(ModBlocks.LEAD_ENCASED_FLUID_PIPE)
                    .register();

    public static final BlockEntityEntry<KineticBlockEntity> LEAD_ENCASED_SHAFT =
            LeadAge.REGISTRATE
                    .blockEntity("lead_encased_shaft", KineticBlockEntity::new)
                    .visual(() -> SingleAxisRotatingVisual::shaft, false)
                    .validBlocks(ModBlocks.LEAD_ENCASED_SHAFT)
                    .renderer(() -> ShaftRenderer::new)
                    .register();

    public static final BlockEntityEntry<SimpleKineticBlockEntity> LEAD_ENCASED_COGWHEEL =
            LeadAge.REGISTRATE
                    .blockEntity("lead_encased_cogwheel", SimpleKineticBlockEntity::new)
                    .visual(() -> EncasedCogVisual::small, false)
                    .validBlocks(ModBlocks.LEAD_ENCASED_COGWHEEL)
                    .renderer(() -> EncasedCogRenderer::small)
                    .register();

    public static final BlockEntityEntry<SimpleKineticBlockEntity> LEAD_ENCASED_LARGE_COGWHEEL =
            LeadAge.REGISTRATE
                    .blockEntity("lead_encased_large_cogwheel", SimpleKineticBlockEntity::new)
                    .visual(() -> EncasedCogVisual::large, false)
                    .validBlocks(ModBlocks.LEAD_ENCASED_LARGE_COGWHEEL)
                    .renderer(() -> EncasedCogRenderer::large)
                    .register();

    public static void register() {}
}
