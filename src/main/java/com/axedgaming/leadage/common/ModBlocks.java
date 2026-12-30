package com.axedgaming.leadage.common;

import com.axedgaming.leadage.common.blocks.LeadSoldierHeadBlock;
import com.axedgaming.leadage.common.items.LeadSoldierHeadItem;
import com.simibubi.create.Create;
import com.simibubi.create.content.decoration.MetalLadderBlock;
import com.tterrag.registrate.util.entry.BlockEntry;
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

    public static void register() {}
}
