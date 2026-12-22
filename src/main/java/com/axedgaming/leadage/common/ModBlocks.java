package com.axedgaming.leadage.common;

import com.axedgaming.leadage.LeadAge;
import com.axedgaming.leadage.common.blocks.LaEncasedCogwheelBlock;
import com.axedgaming.leadage.common.blocks.LaEncasedPipeBlock;
import com.axedgaming.leadage.common.blocks.LaEncasedShaftBlock;
import com.axedgaming.leadage.common.blocks.LeadSoldierHeadBlock;
import com.axedgaming.leadage.common.blocks.StainedGlassTableBlock;
import com.axedgaming.leadage.common.blocks.radio.DiffusionStationBlock;
import com.axedgaming.leadage.common.blocks.radio.RadioAnalyserBlock;
import com.axedgaming.leadage.common.blocks.radio.RadioBlock;
import com.axedgaming.leadage.common.utils.EncasedPipes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogCTBehaviour;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;
import com.simibubi.create.foundation.block.connected.SimpleCTBehaviour;
import com.simibubi.create.foundation.data.BuilderTransformers;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;

import static com.axedgaming.leadage.LeadAge.REGISTRATE;
import static com.simibubi.create.foundation.data.ModelGen.customItemModel;

public class ModBlocks {

    public static final BlockEntry<Block> LEAD_GLANCE =
            REGISTRATE.block("lead_glance", Block::new)
                    .initialProperties(() -> Blocks.IRON_ORE)
                    .properties(p -> p.strength(3.0F))
                    .register();

    public static final BlockEntry<Block> LEAD_BLOCK =
            REGISTRATE.block("lead_block", Block::new)
                    .initialProperties(() -> Blocks.IRON_BLOCK)
                    .properties(p -> p.strength(5.0F, 6.0F))
                    .register();

    public static final BlockEntry<Block> LEAD_BRICKS =
            REGISTRATE.block("lead_bricks", Block::new)
                    .initialProperties(() -> Blocks.IRON_BLOCK)
                    .register();

    public static final BlockEntry<StairBlock> LEAD_BRICK_STAIRS =
            REGISTRATE.block("lead_brick_stairs",
                            p -> new StairBlock(LEAD_BRICKS.get()::defaultBlockState, p))
                    .initialProperties(() -> Blocks.IRON_BLOCK)
                    .register();

    public static final BlockEntry<SlabBlock> LEAD_BRICK_SLAB =
            REGISTRATE.block("lead_brick_slab", SlabBlock::new)
                    .initialProperties(() -> Blocks.IRON_BLOCK)
                    .register();

    public static final BlockEntry<Block> LEAD_TILES =
            REGISTRATE.block("lead_tiles", Block::new)
                    .initialProperties(() -> Blocks.IRON_BLOCK)
                    .register();

    public static final BlockEntry<Block> LEAD_PLATES =
            REGISTRATE.block("lead_plates", Block::new)
                    .initialProperties(() -> Blocks.IRON_BLOCK)
                    .register();

    public static final BlockEntry<GlassBlock> LEAD_GLASS =
            REGISTRATE.block("lead_glass", GlassBlock::new)
                    .initialProperties(() -> Blocks.GLASS)
                    .properties(p -> p.noOcclusion().lightLevel(s -> 3))
                    .register();

    public static final BlockEntry<GlassBlock> POLISHED_LEAD_GLASS =
            REGISTRATE.block("polished_lead_glass", GlassBlock::new)
                    .initialProperties(() -> Blocks.GLASS)
                    .properties(p -> p.noOcclusion().lightLevel(s -> 3))
                    .register();

    public static final BlockEntry<GlassBlock> TILED_LEAD_GLASS =
            REGISTRATE.block("tiled_lead_glass", GlassBlock::new)
                    .initialProperties(() -> Blocks.GLASS)
                    .properties(p -> p.noOcclusion().lightLevel(s -> 3))
                    .register();

    public static final BlockEntry<LeadSoldierHeadBlock> LEAD_SOLDIER_HEAD =
            REGISTRATE.block("lead_soldier_head", LeadSoldierHeadBlock::new)
                    .initialProperties(() -> LEAD_BLOCK.get())
                    .register();

    public static final BlockEntry<IronBarsBlock> LEAD_BARS =
            REGISTRATE.block("lead_bars", IronBarsBlock::new)
                    .initialProperties(() -> LEAD_BLOCK.get())
                    .properties(p -> p.noOcclusion())
                    .register();

    public static final BlockEntry<CasingBlock> LEAD_CASING =
            REGISTRATE
                    .block("lead_casing", CasingBlock::new)
                    .initialProperties(() -> ModBlocks.LEAD_BLOCK.get())
                    .transform(BuilderTransformers.casing(() -> ModSpriteShifts.LEAD_CASING))
                    .register();

    public static final BlockEntry<LaEncasedPipeBlock> LEAD_ENCASED_FLUID_PIPE =
            EncasedPipes.createEncasedFluidPipe(
                    "lead",
                    LEAD_CASING::get,
                    ModSpriteShifts.LEAD_CASING
            );

    public static final BlockEntry<LaEncasedShaftBlock> LEAD_ENCASED_SHAFT =
            REGISTRATE.block("lead_encased_shaft", p -> new LaEncasedShaftBlock(p, LEAD_CASING::get))
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.noOcclusion())
                    .transform(EncasingRegistry.addVariantTo(AllBlocks.SHAFT))
                    .onRegister(CreateRegistrate.connectedTextures(() -> new EncasedCTBehaviour(ModSpriteShifts.LEAD_CASING)))
                    .onRegister(CreateRegistrate.casingConnectivity((block, cc) -> cc.make(
                            block,
                            ModSpriteShifts.LEAD_CASING,
                            (s, f) -> f.getAxis() != s.getValue(EncasedShaftBlock.AXIS)
                    )))
                    .register();

    public static final BlockEntry<LaEncasedCogwheelBlock> LEAD_ENCASED_COGWHEEL =
            REGISTRATE.block("lead_encased_cogwheel", p -> new LaEncasedCogwheelBlock(p, false, LEAD_CASING::get))
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.noOcclusion())
                    .transform(EncasingRegistry.addVariantTo(AllBlocks.COGWHEEL))
                    .onRegister(CreateRegistrate.connectedTextures(() -> new EncasedCTBehaviour(ModSpriteShifts.LEAD_CASING)))
                    .onRegister(CreateRegistrate.casingConnectivity((block, cc) -> cc.make(
                            block,
                            ModSpriteShifts.LEAD_CASING,
                            (s, f) -> f.getAxis() == s.getValue(EncasedCogwheelBlock.AXIS)
                                    && !s.getValue(f.getAxisDirection() == Direction.AxisDirection.POSITIVE
                                    ? EncasedCogwheelBlock.TOP_SHAFT
                                    : EncasedCogwheelBlock.BOTTOM_SHAFT)
                    )))
                    .register();

    public static final BlockEntry<LaEncasedCogwheelBlock> LEAD_ENCASED_LARGE_COGWHEEL =
            REGISTRATE.block("lead_encased_large_cogwheel", p -> new LaEncasedCogwheelBlock(p, true, LEAD_CASING::get))
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.noOcclusion())
                    .transform(EncasingRegistry.addVariantTo(AllBlocks.LARGE_COGWHEEL))
                    .onRegister(CreateRegistrate.connectedTextures(() -> new EncasedCogCTBehaviour(ModSpriteShifts.LEAD_CASING)))
                    .onRegister(CreateRegistrate.casingConnectivity((block, cc) -> cc.make(
                            block,
                            ModSpriteShifts.LEAD_CASING,
                            (s, f) -> f.getAxis() == s.getValue(EncasedCogwheelBlock.AXIS)
                                    && !s.getValue(f.getAxisDirection() == Direction.AxisDirection.POSITIVE
                                    ? EncasedCogwheelBlock.TOP_SHAFT
                                    : EncasedCogwheelBlock.BOTTOM_SHAFT)
                    )))
                    .register();

    public static final BlockEntry<RadioAnalyserBlock> RADIO_ANALYSER =
            REGISTRATE.block("radio_analyser", RadioAnalyserBlock::new)
                    .initialProperties(() -> Blocks.IRON_BLOCK)
                    .register();

    public static final BlockEntry<RadioBlock> RADIO =
            LeadAge.REGISTRATE.block("radio", RadioBlock::new)
                    .initialProperties(() -> Blocks.IRON_BLOCK)
                    .register();

    public static final BlockEntry<DiffusionStationBlock> DIFFUSION_STATION =
            REGISTRATE.block("diffusion_station", DiffusionStationBlock::new)
                    .initialProperties(() -> Blocks.IRON_BLOCK)
                    .register();

    public static final BlockEntry<StainedGlassTableBlock> STAINED_GLASS_TABLE =
            REGISTRATE.block("stained_glass_table", StainedGlassTableBlock::new)
                    .initialProperties(() -> Blocks.OAK_PLANKS)
                    .properties(p -> p.strength(2.5F).noOcclusion())
                    .register();

    public static final BlockEntry<GlassBlock> STAINED_GLASS_BASIC =
            REGISTRATE.block("stained_glass_basic", GlassBlock::new)
                    .initialProperties(() -> Blocks.GLASS)
                    .properties(p -> p.noOcclusion())
                    .register();

    public static final BlockEntry<GlassBlock> STAINED_GLASS_DIAMOND =
            REGISTRATE.block("stained_glass_diamond", GlassBlock::new)
                    .initialProperties(() -> Blocks.GLASS)
                    .properties(p -> p.noOcclusion())
                    .register();

    public static final BlockEntry<GlassBlock> STAINED_GLASS_CROSS =
            REGISTRATE.block("stained_glass_cross", GlassBlock::new)
                    .initialProperties(() -> Blocks.GLASS)
                    .properties(p -> p.noOcclusion())
                    .register();

    public static final BlockEntry<GlassBlock> STAINED_GLASS_ROSETTE =
            REGISTRATE.block("stained_glass_rosette", GlassBlock::new)
                    .initialProperties(() -> Blocks.GLASS)
                    .properties(p -> p.noOcclusion())
                    .register();

    public static final BlockEntry<GlassBlock> STAINED_GLASS_CATHEDRAL =
            REGISTRATE.block("stained_glass_cathedral", GlassBlock::new)
                    .initialProperties(() -> Blocks.GLASS)
                    .properties(p -> p.noOcclusion())
                    .onRegister(CreateRegistrate.connectedTextures(() -> new SimpleCTBehaviour(ModSpriteShifts.STAINED_GLASS_CATHEDRAL)))
                    .register();

    public static void register() {}
}