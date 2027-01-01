package com.axedgaming.leadage.common;

import com.axedgaming.leadage.common.blocks.LaEncasedCogwheelBlock;
import com.axedgaming.leadage.common.blocks.LaEncasedPipeBlock;
import com.axedgaming.leadage.common.blocks.LaEncasedShaftBlock;
import com.axedgaming.leadage.common.blocks.LeadSoldierHeadBlock;
import com.axedgaming.leadage.common.blocks.radio.DiffusionStationBlock;
import com.axedgaming.leadage.common.blocks.radio.RadioAnalyserBlock;
import com.axedgaming.leadage.common.blocks.radio.RadioBlock;
import com.axedgaming.leadage.common.items.LeadSoldierHeadItem;
import com.axedgaming.leadage.common.items.radio.RadioItem;
import com.axedgaming.leadage.common.utils.EncasedPipes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.Create;
import com.simibubi.create.content.decoration.MetalLadderBlock;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogCTBehaviour;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;
import com.simibubi.create.foundation.data.BuilderTransformers;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.createmod.catnip.data.Couple;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.Tags;

import static com.axedgaming.leadage.CreateLeadAge.REGISTRATE;
import static com.simibubi.create.foundation.data.TagGen.axeOrPickaxe;

public class ModBlocks {

    public static final BlockEntry<Block> LEAD_GLANCE = REGISTRATE
            .block("lead_glance", Block::new)
            .initialProperties(() -> Blocks.IRON_ORE)
            .properties(p -> p.strength(3.0F).requiresCorrectToolForDrops())
            .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES_LEAD, Tags.Blocks.ORES)
            .loot((lt, b) -> lt.add(b, lt.createOreDrop(b, ModItems.RAW_GALENA.get())))
            .lang("Lead Glance")
            .item()
            .tag(ModTags.Items.LEAD, ModTags.Items.ORES_LEAD, Tags.Items.ORES)
            .build()
            .register();

    public static final BlockEntry<Block> LEAD_BLOCK = REGISTRATE
            .block("lead_block", Block::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p.strength(5.0F, 6.0F).requiresCorrectToolForDrops())
            .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS_LEAD, Tags.Blocks.STORAGE_BLOCKS)
            .lang("Block Of Lead")
            .item()
            .tag(ModTags.Items.LEAD, ModTags.Items.STORAGE_BLOCKS_LEAD, Tags.Items.STORAGE_BLOCKS)
            .build()
            .register();

    public static final BlockEntry<Block> LEAD_BRICKS = REGISTRATE
            .block("lead_bricks", Block::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL)
            .lang("Lead Bricks")
            .item()
            .tag(ModTags.Items.LEAD)
            .build()
            .register();

    public static final BlockEntry<StairBlock> LEAD_BRICK_STAIRS = REGISTRATE
            .block("lead_brick_stairs", p -> new StairBlock(LEAD_BRICKS.get().defaultBlockState(), p))
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, BlockTags.STAIRS)
            .blockstate((ctx, prov) -> prov.stairsBlock(ctx.get(), prov.modLoc("block/lead_bricks")))
            .lang("Lead Brick Stairs")
            .item()
            .tag(ModTags.Items.LEAD, ItemTags.STAIRS)
            .build()
            .register();

    public static final BlockEntry<SlabBlock> LEAD_BRICK_SLAB = REGISTRATE
            .block("lead_brick_slab", SlabBlock::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, BlockTags.SLABS)
            .blockstate((ctx, prov) -> prov.slabBlock(
                    ctx.get(),
                    prov.modLoc("block/lead_bricks"),
                    prov.modLoc("block/lead_bricks")
            ))
            .loot((lt, b) -> lt.add(b, lt.createSlabItemTable(b)))
            .lang("Lead Brick Slab")
            .item()
            .tag(ModTags.Items.LEAD, ItemTags.SLABS)
            .build()
            .register();

    public static final BlockEntry<Block> LEAD_TILES = REGISTRATE
            .block("lead_tiles", Block::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL)
            .lang("Lead Tiles")
            .item()
            .tag(ModTags.Items.LEAD)
            .build()
            .register();

    public static final BlockEntry<Block> LEAD_PLATES = REGISTRATE
            .block("lead_plates", Block::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL)
            .lang("Lead Plates")
            .item()
            .tag(ModTags.Items.LEAD)
            .build()
            .register();

    public static final BlockEntry<TransparentBlock> LEAD_GLASS = REGISTRATE
            .block("lead_glass", TransparentBlock::new)
            .initialProperties(() -> Blocks.GLASS)
            .properties(p -> p.noOcclusion().lightLevel(s -> 3))
            .tag(Tags.Blocks.GLASS_BLOCKS)
            .blockstate((ctx, prov) -> prov.simpleBlock(
                    ctx.get(),
                    prov.models().cubeAll(ctx.getName(), prov.modLoc("block/" + ctx.getName())).renderType("translucent")
            ))
            .loot((lt, b) -> lt.dropWhenSilkTouch(b))
            .lang("Lead Glass")
            .item()
            .tag(ModTags.Items.LEAD, Tags.Items.GLASS_BLOCKS)
            .build()
            .register();

    public static final BlockEntry<TransparentBlock> POLISHED_LEAD_GLASS = REGISTRATE
            .block("polished_lead_glass", TransparentBlock::new)
            .initialProperties(() -> Blocks.GLASS)
            .properties(p -> p.noOcclusion().lightLevel(s -> 3))
            .tag(Tags.Blocks.GLASS_BLOCKS)
            .blockstate((ctx, prov) -> prov.simpleBlock(
                    ctx.get(),
                    prov.models().cubeAll(ctx.getName(), prov.modLoc("block/" + ctx.getName())).renderType("translucent")
            ))
            .loot((lt, b) -> lt.dropWhenSilkTouch(b))
            .lang("Polished Lead Glass")
            .item()
            .tag(ModTags.Items.LEAD, Tags.Items.GLASS_BLOCKS)
            .build()
            .register();

    public static final BlockEntry<TransparentBlock> TILED_LEAD_GLASS = REGISTRATE
            .block("tiled_lead_glass", TransparentBlock::new)
            .initialProperties(() -> Blocks.GLASS)
            .properties(p -> p.noOcclusion().lightLevel(s -> 3))
            .tag(Tags.Blocks.GLASS_BLOCKS)
            .blockstate((ctx, prov) -> prov.simpleBlock(
                    ctx.get(),
                    prov.models().cubeAll(ctx.getName(), prov.modLoc("block/" + ctx.getName())).renderType("translucent")
            ))
            .loot((lt, b) -> lt.dropWhenSilkTouch(b))
            .lang("Tiled Lead Glass")
            .item()
            .tag(ModTags.Items.LEAD, Tags.Items.GLASS_BLOCKS)
            .build()
            .register();

    public static final BlockEntry<IronBarsBlock> LEAD_BARS = REGISTRATE
            .block("lead_bars", IronBarsBlock::new)
            .initialProperties(() -> Blocks.IRON_BARS)
            .properties(p -> p.noOcclusion().requiresCorrectToolForDrops())
            .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL)
            .blockstate((ctx, prov) -> prov.paneBlockWithRenderType(
                    ctx.get(),
                    prov.modLoc("block/lead_bars"),
                    prov.modLoc("block/lead_bars_edge"),
                    "cutout_mipped"
            ))
            .lang("Lead Bars")
            .item()
            .model((ctx, prov) -> prov.singleTexture(
                    ctx.getName(),
                    prov.mcLoc("item/generated"),
                    "layer0",
                    prov.modLoc("block/lead_bars")
            ))
            .tag(ModTags.Items.LEAD)
            .build()
            .register();

    public static final BlockEntry<MetalLadderBlock> LEAD_LADDER = REGISTRATE
            .block("lead_ladder", MetalLadderBlock::new)
            .initialProperties(() -> Blocks.LADDER)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).sound(SoundType.METAL).noOcclusion())
            .tag(BlockTags.CLIMBABLE, BlockTags.MINEABLE_WITH_PICKAXE)
            .blockstate((ctx, prov) -> prov.horizontalBlock(
                    ctx.get(),
                    prov.models()
                            .getBuilder(ctx.getName())
                            .parent(new ModelFile.UncheckedModelFile(Create.asResource("block/ladder")))
                            .renderType("cutout")
                            .texture("0", prov.modLoc("block/lead_ladder_hoop"))
                            .texture("1", prov.modLoc("block/lead_ladder"))
                            .texture("particle", prov.modLoc("block/lead_ladder"))
            ))
            .lang("Lead Ladder")
            .item()
            .model((ctx, prov) -> prov.singleTexture(
                    ctx.getName(),
                    prov.mcLoc("item/generated"),
                    "layer0",
                    prov.modLoc("block/lead_ladder")
            ))
            .tag(ModTags.Items.LEAD)
            .build()
            .register();

    public static final BlockEntry<LeadSoldierHeadBlock> LEAD_SOLDIER_HEAD = REGISTRATE
            .block("lead_soldier_head", LeadSoldierHeadBlock::new)
            .initialProperties(LEAD_BLOCK)
            .properties(p -> p.noOcclusion().requiresCorrectToolForDrops())
            .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL)
            .blockstate((ctx, prov) -> prov.horizontalBlock(
                    ctx.get(),
                    prov.models()
                            .getBuilder(ctx.getName())
                            .parent(new ModelFile.UncheckedModelFile(prov.modLoc("custom/golem_head")))
                            .renderType("cutout")
                            .texture("0", prov.modLoc("block/golem_head"))
                            .texture("all", prov.modLoc("block/golem_head"))
                            .texture("particle", prov.modLoc("block/lead_block"))
            ))
            .lang("Lead Soldier Head")
            .item(LeadSoldierHeadItem::new)
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/lead_soldier_head")))
            .build()
            .register();

    /* Casing & Encased Blocks */
    public static final BlockEntry<CasingBlock> LEAD_CASING = REGISTRATE
            .block("lead_casing", CasingBlock::new)
            .initialProperties(LEAD_BLOCK)
            .transform(BuilderTransformers.casing(() -> ModSpriteShifts.LEAD_CASING))
            .lang("Lead Casing")
            .register();

    public static final BlockEntry<LaEncasedPipeBlock> LEAD_ENCASED_FLUID_PIPE =
            EncasedPipes.createEncasedFluidPipe(
                    "lead",
                    LEAD_CASING::get,
                    ModSpriteShifts.LEAD_CASING
            );

    public static final BlockEntry<LaEncasedShaftBlock> LEAD_ENCASED_SHAFT = REGISTRATE
            .block("lead_encased_shaft", p -> new LaEncasedShaftBlock(p, LEAD_CASING::get))
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion())
            .transform(axeOrPickaxe())
            .blockstate(NonNullBiConsumer.noop())
            .loot((p, b) -> p.dropOther(b, AllBlocks.SHAFT.get()))
            .transform(EncasingRegistry.addVariantTo(AllBlocks.SHAFT))
            .onRegister(CreateRegistrate.connectedTextures(() -> new EncasedCTBehaviour(ModSpriteShifts.LEAD_CASING)))
            .onRegister(CreateRegistrate.casingConnectivity((block, cc) -> cc.make(
                    block,
                    ModSpriteShifts.LEAD_CASING,
                    (s, f) -> f.getAxis() != s.getValue(EncasedShaftBlock.AXIS)
            )))
            .lang("Lead Encased Shaft")
            .register();

    public static final BlockEntry<LaEncasedCogwheelBlock> LEAD_ENCASED_COGWHEEL = REGISTRATE
            .block("lead_encased_cogwheel", p -> new LaEncasedCogwheelBlock(p, false, LEAD_CASING::get))
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion())
            .transform(axeOrPickaxe())
            .blockstate(NonNullBiConsumer.noop())
            .loot((p, b) -> p.dropOther(b, AllBlocks.COGWHEEL.get()))
            .transform(EncasingRegistry.addVariantTo(AllBlocks.COGWHEEL))
            .onRegister(CreateRegistrate.connectedTextures(() -> new EncasedCogCTBehaviour(
                    ModSpriteShifts.LEAD_CASING,
                    Couple.create(
                            ModSpriteShifts.LEAD_ENCASED_COGWHEEL_SIDE,
                            ModSpriteShifts.LEAD_ENCASED_COGWHEEL_OTHERSIDE
                    )
            )))
            .onRegister(CreateRegistrate.casingConnectivity((block, cc) -> cc.make(
                    block,
                    ModSpriteShifts.LEAD_CASING,
                    (s, f) -> f.getAxis() == s.getValue(EncasedCogwheelBlock.AXIS)
                            && !s.getValue(f.getAxisDirection() == Direction.AxisDirection.POSITIVE
                            ? EncasedCogwheelBlock.TOP_SHAFT
                            : EncasedCogwheelBlock.BOTTOM_SHAFT)
            )))
            .lang("Lead Encased Cogwheel")
            .register();

    public static final BlockEntry<LaEncasedCogwheelBlock> LEAD_ENCASED_LARGE_COGWHEEL = REGISTRATE
            .block("lead_encased_large_cogwheel", p -> new LaEncasedCogwheelBlock(p, true, LEAD_CASING::get))
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion())
            .transform(axeOrPickaxe())
            .blockstate(NonNullBiConsumer.noop())
            .loot((p, b) -> p.dropOther(b, AllBlocks.LARGE_COGWHEEL.get()))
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
            .lang("Lead Encased Large Cogwheel")
            .register();

    /* Radio Blocks */
    public static final BlockEntry<RadioBlock> RADIO = REGISTRATE
            .block("radio", RadioBlock::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p.noOcclusion().requiresCorrectToolForDrops())
            .tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .blockstate((ctx, prov) -> prov.horizontalBlock(
                    ctx.get(),
                    prov.models()
                            .getBuilder(ctx.getName())
                            .parent(new ModelFile.UncheckedModelFile(prov.modLoc("custom/radio")))
                            .renderType("cutout")
                            .texture("1", prov.modLoc("block/radio"))
                            .texture("all", prov.modLoc("block/radio"))
                            .texture("particle", prov.modLoc("block/radio"))
            ))
            .lang("Radio")
            .item(RadioItem::new)
            .properties(p -> p.stacksTo(1))
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/radio")))
            .build()
            .register();

    public static final BlockEntry<RadioAnalyserBlock> RADIO_ANALYSER = REGISTRATE
            .block("radio_analyser", RadioAnalyserBlock::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p.requiresCorrectToolForDrops())
            .tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .blockstate((ctx, prov) -> {
                ModelFile model = prov.models()
                        .cube(
                                ctx.getName(),
                                prov.modLoc("block/radio_analyzer_top"),
                                prov.modLoc("block/radio_analyzer_top"),
                                prov.modLoc("block/radio_analyzer_front"),
                                prov.modLoc("block/radio_analyzer_side"),
                                prov.modLoc("block/radio_analyzer_side"),
                                prov.modLoc("block/radio_analyzer_side")
                        )
                        .texture("particle", prov.modLoc("block/radio_analyzer_side"));
                prov.horizontalBlock(ctx.get(), state -> model);
            })
            .lang("Radio Analyser")
            .item()
            .properties(p -> p.stacksTo(1))
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/radio_analyser")))
            .build()
            .register();

    public static final BlockEntry<DiffusionStationBlock> DIFFUSION_STATION = REGISTRATE
            .block("diffusion_station", DiffusionStationBlock::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p.requiresCorrectToolForDrops())
            .tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .blockstate((ctx, prov) -> prov.horizontalBlock(
                    ctx.get(),
                    prov.models().orientable(
                            ctx.getName(),
                            prov.modLoc("block/radio_analyzer_side"),
                            prov.modLoc("block/radio_analyzer_front"),
                            prov.modLoc("block/radio_analyzer_top")
                    )
            ))
            .lang("Diffusion Station")
            .item()
            .properties(p -> p.stacksTo(1))
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/diffusion_station")))
            .build()
            .register();

    public static void register() {}
}
