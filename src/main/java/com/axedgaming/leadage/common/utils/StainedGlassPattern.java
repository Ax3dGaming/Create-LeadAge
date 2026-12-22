package com.axedgaming.leadage.common.utils;

import com.axedgaming.leadage.common.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public enum StainedGlassPattern {
    // Basic patterns: craftable with 2 identical glass panes
    DIAMOND("diamond", Category.BASIC, () -> ModItems.STAINED_GLASS_DIAMOND.get()),
    CROSS("cross", Category.BASIC, () -> ModItems.STAINED_GLASS_CROSS.get()),

    // Unique patterns: custom multi-color / specific recipes
    ROSETTE("rosette", Category.UNIQUE, () -> ModItems.STAINED_GLASS_ROSETTE.get()),

    // Connected patterns: custom CTM multi-block stained glass
    CATHEDRAL("cathedral", Category.CONNECTED, () -> ModItems.STAINED_GLASS_CATHEDRAL.get());

    public enum Category {
        BASIC("basic"),
        UNIQUE("unique"),
        CONNECTED("connected");

        private final String id;

        Category(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }

        public String getTranslationKey() {
            return "ui.leadage.pattern.category." + id;
        }
    }

    private final String id;
    private final Category category;
    private final Supplier<Item> previewItem;

    StainedGlassPattern(String id, Category category, Supplier<Item> previewItem) {
        this.id = id;
        this.category = category;
        this.previewItem = previewItem;
    }

    public String getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public ItemStack getPreviewStack() {
        return new ItemStack(previewItem.get());
    }

    public String getTranslationKey() {
        return "pattern.leadage." + id;
    }

    @Nullable
    public static StainedGlassPattern byId(@Nullable String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        for (StainedGlassPattern pattern : values()) {
            if (pattern.id.equals(id)) {
                return pattern;
            }
        }
        return null;
    }

    public static List<StainedGlassPattern> byCategory(Category category) {
        return Arrays.stream(values())
                .filter(p -> p.category == category)
                .toList();
    }
}
