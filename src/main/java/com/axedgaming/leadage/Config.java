package com.axedgaming.leadage;

import net.neoforged.neoforge.common.ModConfigSpec;

import static com.axedgaming.leadage.CreateLeadAge.REGISTRATE;

public final class Config {

    public static final ModConfigSpec COMMON_SPEC;

    /* Diving Weight */
    public static final ModConfigSpec.IntValue MAX_DIVING_WEIGHT;
    public static final ModConfigSpec.DoubleValue MIN_JUMP_VELOCITY;
    public static final ModConfigSpec.BooleanValue DIVING_WEIGHT_IGNORE_CREATIVE;

    /* Ceruse */
    public static final ModConfigSpec.IntValue CERUSE_DURATION;
    public static final ModConfigSpec.IntValue CERUSE_COOLDOWN;
    public static final ModConfigSpec.IntValue CERUSE_AGGRO_RANGE;
    public static final ModConfigSpec.BooleanValue CERUSE_PARTICLES;

    /* Salt */
    public static final ModConfigSpec.IntValue SALT_RADIUS;
    public static final ModConfigSpec.IntValue SALT_PERCENTAGE;

    /* Saturnism */
    public static final ModConfigSpec.IntValue SATURNISM_CRAFT;
    public static final ModConfigSpec.IntValue SATURNISM_PASSIVE;
    public static final ModConfigSpec.IntValue SATURNISM_FOOD;
    public static final ModConfigSpec.IntValue SATURNISM_SLEEP;
    public static final ModConfigSpec.IntValue SATURNISM_SLEEP_WITH_LEAD;
    public static final ModConfigSpec.IntValue SATURNISM_EFFECT_THRESHOLD;

    /* Lead Tools */
    public static final ModConfigSpec.IntValue SATURNISM_HIT;
    public static final ModConfigSpec.IntValue LEAD_NAUSEA_CHANCE;
    public static final ModConfigSpec.IntValue LEAD_POISON_CHANCE;
    public static final ModConfigSpec.IntValue LEAD_NAUSEA_DURATION;
    public static final ModConfigSpec.IntValue LEAD_POISON_DURATION;

    /* Radio */
    public static final ModConfigSpec.IntValue RADIO_RANGE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("diving_weight");

        MAX_DIVING_WEIGHT = builder
                .comment("Maximum number of diving weights taken into account")
                .defineInRange("maxWeight", 128, 1, 1024);

        MIN_JUMP_VELOCITY = builder
                .comment("Minimum jump Y velocity when fully weighted (0.42 = normal jump)")
                .defineInRange("minJumpVelocity", 0.18D, 0.0D, 1.0D);

        DIVING_WEIGHT_IGNORE_CREATIVE = builder
                .comment("Does the diving weight ignore creative mode")
                .define("divingWeightIgnoreCreative", true);

        builder.pop();

        builder.push("ceruse");

        CERUSE_DURATION = builder
                .comment("Duration of the effect given by the ceruse item (in s)")
                .defineInRange("ceruseDuration", 60, 1, 240);

        CERUSE_COOLDOWN = builder
                .comment("Cooldown of the ceruse item duration (in s)")
                .defineInRange("ceruseCooldown", 5, 1, 30);

        CERUSE_AGGRO_RANGE = builder
                .comment("The range where the mobs aggro you when ceruse is applied (in blocks)")
                .defineInRange("ceruseAggroRange", 8, 1, 20);

        CERUSE_PARTICLES = builder
                .comment("Enables or not the particles effect for the player")
                .define("doesEmitParticles", true);

        builder.pop();

        builder.push("salt");

        SALT_RADIUS = builder
                .comment("The radius where the salt transforms blocks")
                .defineInRange("saltRadius", 3, 1, 6);

        SALT_PERCENTAGE = builder
                .comment("The percentage of blocks transformed by salt")
                .defineInRange("saltPercentage", 50, 10, 100);

        builder.pop();

        builder.push("saturnism");

        SATURNISM_CRAFT = builder
                .comment("The gain in lead value when you craft or cook something relative to lead")
                .defineInRange("saturnismCraft", 2, 1, 10);

        SATURNISM_PASSIVE = builder
                .comment("The gain in passive lead value when you have something relative to lead on you")
                .defineInRange("saturnismPassive", 5, 1, 20);

        SATURNISM_FOOD = builder
                .comment("The gain of lead value when you eat lead poisoned food")
                .defineInRange("saturnismFood", 250, 100, 1000);

        SATURNISM_SLEEP = builder
                .comment("The loss of lead value when you sleep")
                .defineInRange("saturnismSleep", 50, 10, 100);

        SATURNISM_SLEEP_WITH_LEAD = builder
                .comment("The loss of lead value when you sleep with lead items on you")
                .defineInRange("saturnismSleepWithLead", 20, 5, 60);

        SATURNISM_EFFECT_THRESHOLD = builder
                .comment("The lead value you need to have to get the Saturnism effect")
                .defineInRange("saturnismEffectThreshold", 450, 200, 2000);

        builder.pop();

        builder.push("lead_tools");

        SATURNISM_HIT = builder
                .comment("Saturnism added when hit by a lead tool")
                .defineInRange("saturnismHit", 2, 0, 100);

        LEAD_NAUSEA_CHANCE = builder
                .comment("Chance to apply nausea on hit")
                .defineInRange("leadNauseaChance", 25, 0, 100);

        LEAD_POISON_CHANCE = builder
                .comment("Chance to apply poison on hit")
                .defineInRange("leadPoisonChance", 12, 0, 100);

        LEAD_NAUSEA_DURATION = builder
                .comment("Duration of the nausea effect (in s)")
                .defineInRange("leadNauseaDuration", 30, 20, 120);

        LEAD_POISON_DURATION = builder
                .comment("Duration of the poison effect (in s)")
                .defineInRange("leadPoisonDuration", 30, 20, 120);

        builder.pop();

        builder.push("radio");

        RADIO_RANGE = builder
                .comment("Range where the Radio block broadcasts message")
                .defineInRange("radioRange", 16, 8, 64);

        builder.pop();

        COMMON_SPEC = builder.build();
    }

    public static void registerLang() {
        REGISTRATE.addRawLang("leadage.configuration.title", "Create: Lead Age Config");
        REGISTRATE.addRawLang("leadage.configuration.section.leadage.common.toml", "Common Settings");
        REGISTRATE.addRawLang("leadage.configuration.section.leadage.common.toml.title", "Create: Lead Age — Common Settings");

        /* Sections */
        REGISTRATE.addRawLang("leadage.configuration.diving_weight", "Diving Weight");
        REGISTRATE.addRawLang("leadage.configuration.diving_weight.tooltip", "Settings for Diving Weights behavior.");
        REGISTRATE.addRawLang("leadage.configuration.ceruse", "Ceruse");
        REGISTRATE.addRawLang("leadage.configuration.ceruse.tooltip", "Settings for Ceruse and Masking effect.");
        REGISTRATE.addRawLang("leadage.configuration.salt", "Lead Salt");
        REGISTRATE.addRawLang("leadage.configuration.salt.tooltip", "Settings for Lead Salt block transformation.");
        REGISTRATE.addRawLang("leadage.configuration.saturnism", "Saturnism");
        REGISTRATE.addRawLang("leadage.configuration.saturnism.tooltip", "Settings for Lead Poisoning (Saturnism) mechanics.");
        REGISTRATE.addRawLang("leadage.configuration.lead_tools", "Lead Tools");
        REGISTRATE.addRawLang("leadage.configuration.lead_tools.tooltip", "Settings for Lead Tools combat effects.");
        REGISTRATE.addRawLang("leadage.configuration.radio", "Radio");
        REGISTRATE.addRawLang("leadage.configuration.radio.tooltip", "Settings for the Radio system.");

        /* Diving Weight */
        REGISTRATE.addRawLang("leadage.configuration.maxWeight", "Max Diving Weights");
        REGISTRATE.addRawLang("leadage.configuration.maxWeight.tooltip", "Maximum number of diving weights taken into account.");
        REGISTRATE.addRawLang("leadage.configuration.minJumpVelocity", "Min Jump Velocity");
        REGISTRATE.addRawLang("leadage.configuration.minJumpVelocity.tooltip", "Minimum jump Y velocity when fully weighted (0.42 = normal jump).");
        REGISTRATE.addRawLang("leadage.configuration.divingWeightIgnoreCreative", "Ignore Creative Mode");
        REGISTRATE.addRawLang("leadage.configuration.divingWeightIgnoreCreative.tooltip", "Whether diving weights ignore players in Creative mode.");

        /* Ceruse */
        REGISTRATE.addRawLang("leadage.configuration.ceruseDuration", "Ceruse Duration (s)");
        REGISTRATE.addRawLang("leadage.configuration.ceruseDuration.tooltip", "Duration of the Masking effect given by Ceruse, in seconds.");
        REGISTRATE.addRawLang("leadage.configuration.ceruseCooldown", "Ceruse Cooldown (s)");
        REGISTRATE.addRawLang("leadage.configuration.ceruseCooldown.tooltip", "Cooldown of the Ceruse item after use, in seconds.");
        REGISTRATE.addRawLang("leadage.configuration.ceruseAggroRange", "Ceruse Aggro Range");
        REGISTRATE.addRawLang("leadage.configuration.ceruseAggroRange.tooltip", "Maximum range (in blocks) at which mobs keep aggro on a masked player.");
        REGISTRATE.addRawLang("leadage.configuration.doesEmitParticles", "Emit Particles");
        REGISTRATE.addRawLang("leadage.configuration.doesEmitParticles.tooltip", "Whether the Masking effect emits potion particles.");

        /* Salt */
        REGISTRATE.addRawLang("leadage.configuration.saltRadius", "Salt Radius");
        REGISTRATE.addRawLang("leadage.configuration.saltRadius.tooltip", "Radius (in blocks) where Lead Salt transforms grass and farmland.");
        REGISTRATE.addRawLang("leadage.configuration.saltPercentage", "Salt Transformation Chance (%)");
        REGISTRATE.addRawLang("leadage.configuration.saltPercentage.tooltip", "Percentage of eligible blocks transformed by Lead Salt.");

        /* Saturnism */
        REGISTRATE.addRawLang("leadage.configuration.saturnismCraft", "Saturnism on Craft/Smelt");
        REGISTRATE.addRawLang("leadage.configuration.saturnismCraft.tooltip", "Saturnism gained when crafting or smelting lead-related items.");
        REGISTRATE.addRawLang("leadage.configuration.saturnismPassive", "Passive Saturnism Gain");
        REGISTRATE.addRawLang("leadage.configuration.saturnismPassive.tooltip", "Passive saturnism gained per minute while carrying lead items.");
        REGISTRATE.addRawLang("leadage.configuration.saturnismFood", "Saturnism from Poisoned Food");
        REGISTRATE.addRawLang("leadage.configuration.saturnismFood.tooltip", "Saturnism gained when eating lead-poisoned food.");
        REGISTRATE.addRawLang("leadage.configuration.saturnismSleep", "Saturnism Loss on Sleep");
        REGISTRATE.addRawLang("leadage.configuration.saturnismSleep.tooltip", "Saturnism lost when sleeping without carrying lead.");
        REGISTRATE.addRawLang("leadage.configuration.saturnismSleepWithLead", "Saturnism Loss on Sleep (With Lead)");
        REGISTRATE.addRawLang("leadage.configuration.saturnismSleepWithLead.tooltip", "Saturnism lost when sleeping while carrying lead items.");
        REGISTRATE.addRawLang("leadage.configuration.saturnismEffectThreshold", "Saturnism Effect Threshold");
        REGISTRATE.addRawLang("leadage.configuration.saturnismEffectThreshold.tooltip", "Minimum saturnism value required to trigger the Saturnism effect.");

        /* Lead Tools */
        REGISTRATE.addRawLang("leadage.configuration.saturnismHit", "Saturnism on Hit");
        REGISTRATE.addRawLang("leadage.configuration.saturnismHit.tooltip", "Saturnism added to a player when hit by a lead tool.");
        REGISTRATE.addRawLang("leadage.configuration.leadNauseaChance", "Nausea Chance (%)");
        REGISTRATE.addRawLang("leadage.configuration.leadNauseaChance.tooltip", "Chance to apply Nausea on hit with a lead tool.");
        REGISTRATE.addRawLang("leadage.configuration.leadPoisonChance", "Poison Chance (%)");
        REGISTRATE.addRawLang("leadage.configuration.leadPoisonChance.tooltip", "Chance to apply Poison on hit with a lead tool.");
        REGISTRATE.addRawLang("leadage.configuration.leadNauseaDuration", "Nausea Duration (s)");
        REGISTRATE.addRawLang("leadage.configuration.leadNauseaDuration.tooltip", "Duration of the Nausea effect applied by lead tools, in seconds.");
        REGISTRATE.addRawLang("leadage.configuration.leadPoisonDuration", "Poison Duration (s)");
        REGISTRATE.addRawLang("leadage.configuration.leadPoisonDuration.tooltip", "Duration of the Poison effect applied by lead tools, in seconds.");

        /* Radio */
        REGISTRATE.addRawLang("leadage.configuration.radioRange", "Radio Broadcast Range");
        REGISTRATE.addRawLang("leadage.configuration.radioRange.tooltip", "Range (in blocks) within which a placed Radio block broadcasts messages.");
    }

    private Config() {}
}
