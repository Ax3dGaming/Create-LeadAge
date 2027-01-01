package com.axedgaming.leadage.common;

import com.axedgaming.leadage.common.items.CeruseItem;
import com.axedgaming.leadage.common.items.DivingWeightItem;
import com.axedgaming.leadage.common.items.SaltItem;
import com.axedgaming.leadage.common.items.TicketItem;
import com.axedgaming.leadage.common.items.radio.PortableRadioItem;
import com.axedgaming.leadage.common.materials.LeadTier;
import com.simibubi.create.AllTags;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.Tags;

import static com.axedgaming.leadage.CreateLeadAge.REGISTRATE;

public class ModItems {

    /* Simple Items */
    public static final ItemEntry<Item> RAW_GALENA = REGISTRATE
            .item("raw_galena", Item::new)
            .tag(ModTags.Items.LEAD, ModTags.Items.RAW_MATERIALS_LEAD, Tags.Items.RAW_MATERIALS)
            .lang("Raw Galena")
            .register();

    public static final ItemEntry<Item> CRUSHED_GALENA = REGISTRATE
            .item("crushed_galena", Item::new)
            .tag(ModTags.Items.LEAD, AllTags.AllItemTags.CRUSHED_RAW_MATERIALS.tag)
            .lang("Crushed Galena")
            .register();

    public static final ItemEntry<Item> LEAD_INGOT = REGISTRATE
            .item("lead_ingot", Item::new)
            .tag(ModTags.Items.LEAD, ModTags.Items.INGOTS_LEAD, Tags.Items.INGOTS)
            .lang("Lead Ingot")
            .register();

    public static final ItemEntry<Item> LEAD_NUGGET = REGISTRATE
            .item("lead_nugget", Item::new)
            .tag(ModTags.Items.LEAD, ModTags.Items.NUGGETS_LEAD, Tags.Items.NUGGETS)
            .lang("Lead Nugget")
            .register();

    public static final ItemEntry<Item> LEAD_SHEET = REGISTRATE
            .item("lead_sheet", Item::new)
            .tag(ModTags.Items.LEAD, ModTags.Items.PLATES_LEAD, AllTags.AllItemTags.PLATES.tag)
            .lang("Lead Sheet")
            .register();

    /* Complex Items */
    public static final ItemEntry<SaltItem> LEAD_SALT = REGISTRATE
            .item("lead_salt", SaltItem::new)
            .tag(ModTags.Items.LEAD)
            .lang("Lead Salt")
            .register();

    public static final ItemEntry<CeruseItem> CERUSE = REGISTRATE
            .item("ceruse", CeruseItem::new)
            .lang("Ceruse")
            .register();

    public static final ItemEntry<DivingWeightItem> DIVING_WEIGHT = REGISTRATE
            .item("diving_weight", DivingWeightItem::new)
            .model((ctx, prov) -> prov.getBuilder(ctx.getName())
                    .parent(new ModelFile.UncheckedModelFile(prov.modLoc("custom/diving_weight")))
                    .texture("0", prov.modLoc("block/diving_weight"))
                    .texture("particle", prov.modLoc("item/diving_weight")))
            .lang("Diving Weight")
            .register();

    /* Lead Tools */
    public static final ItemEntry<PickaxeItem> LEAD_PICKAXE = REGISTRATE
            .item("lead_pickaxe", p -> new PickaxeItem(
                    LeadTier.LEAD,
                    p.stacksTo(1).attributes(PickaxeItem.createAttributes(LeadTier.LEAD, 1.0F, -2.8F))
            ))
            .model((ctx, prov) -> prov.handheld(ctx))
            .tag(ModTags.Items.LEAD, ModTags.Items.LEAD_TOOLS, ItemTags.PICKAXES)
            .lang("Lead Pickaxe")
            .register();

    public static final ItemEntry<AxeItem> LEAD_AXE = REGISTRATE
            .item("lead_axe", p -> new AxeItem(
                    LeadTier.LEAD,
                    p.stacksTo(1).attributes(AxeItem.createAttributes(LeadTier.LEAD, 5.0F, -3.1F))
            ))
            .model((ctx, prov) -> prov.handheld(ctx))
            .tag(ModTags.Items.LEAD, ModTags.Items.LEAD_TOOLS, ItemTags.AXES)
            .lang("Lead Axe")
            .register();

    public static final ItemEntry<HoeItem> LEAD_HOE = REGISTRATE
            .item("lead_hoe", p -> new HoeItem(
                    LeadTier.LEAD,
                    p.stacksTo(1).attributes(HoeItem.createAttributes(LeadTier.LEAD, -2.0F, -1.0F))
            ))
            .model((ctx, prov) -> prov.handheld(ctx))
            .tag(ModTags.Items.LEAD, ModTags.Items.LEAD_TOOLS, ItemTags.HOES)
            .lang("Lead Hoe")
            .register();

    public static final ItemEntry<ShovelItem> LEAD_SHOVEL = REGISTRATE
            .item("lead_shovel", p -> new ShovelItem(
                    LeadTier.LEAD,
                    p.stacksTo(1).attributes(ShovelItem.createAttributes(LeadTier.LEAD, 1.5F, -3.0F))
            ))
            .model((ctx, prov) -> prov.handheld(ctx))
            .tag(ModTags.Items.LEAD, ModTags.Items.LEAD_TOOLS, ItemTags.SHOVELS)
            .lang("Lead Shovel")
            .register();

    public static final ItemEntry<SwordItem> LEAD_SWORD = REGISTRATE
            .item("lead_sword", p -> new SwordItem(
                    LeadTier.LEAD,
                    p.stacksTo(1).attributes(SwordItem.createAttributes(LeadTier.LEAD, 3, -2.4F))
            ))
            .model((ctx, prov) -> prov.handheld(ctx))
            .tag(ModTags.Items.LEAD, ModTags.Items.LEAD_TOOLS, ItemTags.SWORDS)
            .lang("Lead Sword")
            .register();

    /* Lead Soldier Items */
    public static final ItemEntry<Item> INCOMPLETE_LEAD_SOLDIER_HEAD = REGISTRATE
            .item("incomplete_lead_soldier_head", Item::new)
            .lang("Incomplete Lead Soldier Head")
            .register();

    public static final ItemEntry<DeferredSpawnEggItem> LEAD_SOLDIER_SPAWN_EGG = REGISTRATE
            .item("lead_soldier_spawn_egg", p -> new DeferredSpawnEggItem(
                    ModEntities.LEAD_SOLDIER,
                    0xB7B7B7,
                    0x2B2B2B,
                    p
            ))
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.mcLoc("item/template_spawn_egg")))
            .lang("Lead Soldier Spawn Egg")
            .register();

    /* Radio Items */
    public static final ItemEntry<PortableRadioItem> PORTABLE_RADIO = REGISTRATE
            .item("portable_radio", PortableRadioItem::new)
            .properties(p -> p.stacksTo(1))
            .lang("Portable Radio")
            .register();

    public static final ItemEntry<TicketItem> TICKET = REGISTRATE
            .item("ticket", TicketItem::new)
            .lang("Ticket")
            .register();

    public static void register() {}
}
