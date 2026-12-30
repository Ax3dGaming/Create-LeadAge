package com.axedgaming.leadage.common;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.effects.MaskingEffect;
import com.axedgaming.leadage.common.effects.SaturnismEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEffects {

    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, CreateLeadAge.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> MASKING =
            MOB_EFFECTS.register("masking", MaskingEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> SATURNISM =
            MOB_EFFECTS.register("saturnism", SaturnismEffect::new);

    public static void register(IEventBus bus) {
        MOB_EFFECTS.register(bus);
    }
}
