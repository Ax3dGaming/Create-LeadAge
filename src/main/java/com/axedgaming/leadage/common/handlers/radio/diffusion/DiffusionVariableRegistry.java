package com.axedgaming.leadage.common.handlers.radio.diffusion;

import com.axedgaming.leadage.LeadAge;
import com.axedgaming.leadage.common.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Central registry for Diffusion Station item-based variables.
 * External mods can call {@link #register(DiffusionVariableProvider)} during common setup
 * to add new variable groups (for example moon phases, temperature, etc.).
 */
public class DiffusionVariableRegistry {

    private static final Map<ResourceLocation, DiffusionVariableProvider> PROVIDERS = new LinkedHashMap<>();
    private static boolean defaultsRegistered = false;

    private DiffusionVariableRegistry() {}

    public static void register(DiffusionVariableProvider provider) {
        if (provider != null && provider.id() != null) {
            PROVIDERS.put(provider.id(), provider);
        }
    }

    public static Collection<DiffusionVariableProvider> getProviders() {
        return Collections.unmodifiableCollection(PROVIDERS.values());
    }

    public static boolean isValidItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }

        for (DiffusionVariableProvider provider : PROVIDERS.values()) {
            if (provider.matches(stack)) {
                return true;
            }
        }
        return false;
    }

    public static List<DiffusionVariable> getVariablesForStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return Collections.emptyList();
        }

        List<DiffusionVariable> result = new ArrayList<>();
        for (DiffusionVariableProvider provider : PROVIDERS.values()) {
            if (provider.matches(stack)) {
                result.addAll(provider.variables());
            }
        }
        return result;
    }

    public static String resolveVariables(String template, Level level, BlockPos pos, IItemHandler inventory) {
        if (template == null || template.isEmpty() || level == null || inventory == null) {
            return template == null ? "" : template;
        }

        String result = template;

        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }

            DiffusionContext context = new DiffusionContext(level, pos, stack);

            for (DiffusionVariable variable : getVariablesForStack(stack)) {
                String token = variable.getToken();
                if (result.contains(token)) {
                    result = result.replace(token, variable.resolve(context));
                }
            }
        }

        return result;
    }

    public static void registerDefaults() {
        if (defaultsRegistered) {
            return;
        }
        defaultsRegistered = true;

        // Clock: <time>, <hour>, <minute>, <day>
        register(new DiffusionVariableProvider(
                LeadAge.asResource("clock"),
                ModTags.Items.DIFFUSION_CLOCK,
                "diffusion.leadage.provider.clock",
                List.of(
                        new DiffusionVariable("time", ctx -> {
                            long ticks = (ctx.level().getDayTime() + 6000L) % 24000L;
                            int hour = (int) (ticks / 1000L);
                            int minute = (int) ((ticks % 1000L) * 60L / 1000L);
                            return String.format(Locale.ROOT, "%02d:%02d", hour, minute);
                        }),
                        new DiffusionVariable("hour", ctx -> {
                            long ticks = (ctx.level().getDayTime() + 6000L) % 24000L;
                            int hour = (int) (ticks / 1000L);
                            return String.format(Locale.ROOT, "%02d", hour);
                        }),
                        new DiffusionVariable("minute", ctx -> {
                            long ticks = (ctx.level().getDayTime() + 6000L) % 24000L;
                            int minute = (int) ((ticks % 1000L) * 60L / 1000L);
                            return String.format(Locale.ROOT, "%02d", minute);
                        }),
                        new DiffusionVariable("day", ctx ->
                                String.valueOf(ctx.level().getDayTime() / 24000L))
                )
        ));

        // Compass: <x>, <y>, <z>
        register(new DiffusionVariableProvider(
                LeadAge.asResource("compass"),
                ModTags.Items.DIFFUSION_COMPASS,
                "diffusion.leadage.provider.compass",
                List.of(
                        new DiffusionVariable("x", ctx -> String.valueOf(ctx.pos().getX())),
                        new DiffusionVariable("y", ctx -> String.valueOf(ctx.pos().getY())),
                        new DiffusionVariable("z", ctx -> String.valueOf(ctx.pos().getZ()))
                )
        ));

        // Weather sensor (lightning rod): <weather>
        register(new DiffusionVariableProvider(
                LeadAge.asResource("weather"),
                ModTags.Items.DIFFUSION_WEATHER,
                "diffusion.leadage.provider.weather",
                List.of(
                        new DiffusionVariable("weather", ctx -> {
                            if (ctx.level().isThundering()) {
                                return "Thunder";
                            }
                            if (ctx.level().isRaining()) {
                                return "Rain";
                            }
                            return "Clear";
                        })
                )
        ));
    }
}
