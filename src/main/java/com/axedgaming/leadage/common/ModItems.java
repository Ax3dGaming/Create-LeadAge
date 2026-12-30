package com.axedgaming.leadage.common;

import com.simibubi.create.AllTags;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.Tags;

import static com.axedgaming.leadage.CreateLeadAge.REGISTRATE;

public class ModItems {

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

    public static void register() {}
}
