package com.axedgaming.leadage.datagen;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.ModBlocks;
import com.axedgaming.leadage.common.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ModFrenchLangProvider extends LanguageProvider {

    public ModFrenchLangProvider(PackOutput output) {
        super(output, CreateLeadAge.MODID, "fr_fr");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.leadage", "Create: Lead Age");

        /* Simple Items */
        add(ModItems.RAW_GALENA.get(), "Galène brute");
        add(ModItems.CRUSHED_GALENA.get(), "Galène broyée");
        add(ModItems.LEAD_INGOT.get(), "Lingot de plomb");
        add(ModItems.LEAD_NUGGET.get(), "Pépite de plomb");
        add(ModItems.LEAD_SHEET.get(), "Plaque de plomb");

        /* Simple Blocks */
        add(ModBlocks.LEAD_GLANCE.get(), "Minerai de galène");
        add(ModBlocks.LEAD_BLOCK.get(), "Bloc de plomb");
        add(ModBlocks.LEAD_BRICKS.get(), "Briques de plomb");
        add(ModBlocks.LEAD_BRICK_STAIRS.get(), "Escaliers en briques de plomb");
        add(ModBlocks.LEAD_BRICK_SLAB.get(), "Dalle en briques de plomb");
        add(ModBlocks.LEAD_TILES.get(), "Carreaux de plomb");
        add(ModBlocks.LEAD_PLATES.get(), "Plaques de plomb");
        add(ModBlocks.LEAD_GLASS.get(), "Verre au plomb");
        add(ModBlocks.POLISHED_LEAD_GLASS.get(), "Verre au plomb poli");
        add(ModBlocks.TILED_LEAD_GLASS.get(), "Verre au plomb carrelé");
        add(ModBlocks.LEAD_BARS.get(), "Barreaux de plomb");
        add(ModBlocks.LEAD_LADDER.get(), "Échelle en plomb");

        /* Config Screen */
        add("leadage.configuration.title", "Configuration de Create: Lead Age");
        add("leadage.configuration.section.leadage.common.toml", "Paramètres communs");
        add("leadage.configuration.section.leadage.common.toml.title", "Create: Lead Age — Paramètres communs");

        /* Config Sections */
        add("leadage.configuration.diving_weight", "Poids de plongée");
        add("leadage.configuration.diving_weight.tooltip", "Paramètres des poids de plongée.");
        add("leadage.configuration.ceruse", "Céruse");
        add("leadage.configuration.ceruse.tooltip", "Paramètres de la céruse et de l'effet Masquage.");
        add("leadage.configuration.salt", "Sel de plomb");
        add("leadage.configuration.salt.tooltip", "Paramètres de transformation des blocs par le sel de plomb.");
        add("leadage.configuration.saturnism", "Saturnisme");
        add("leadage.configuration.saturnism.tooltip", "Paramètres de l'empoisonnement au plomb (saturnisme).");
        add("leadage.configuration.lead_tools", "Outils en plomb");
        add("leadage.configuration.lead_tools.tooltip", "Paramètres des effets de combat des outils en plomb.");
        add("leadage.configuration.radio", "Radio");
        add("leadage.configuration.radio.tooltip", "Paramètres du système de radio.");

        /* Diving Weight */
        add("leadage.configuration.maxWeight", "Nombre max de poids");
        add("leadage.configuration.maxWeight.tooltip", "Nombre maximum de poids de plongée pris en compte.");
        add("leadage.configuration.minJumpVelocity", "Vélocité de saut minimale");
        add("leadage.configuration.minJumpVelocity.tooltip", "Vélocité Y minimale du saut à charge maximale (0.42 = saut normal).");
        add("leadage.configuration.divingWeightIgnoreCreative", "Ignorer le mode Créatif");
        add("leadage.configuration.divingWeightIgnoreCreative.tooltip", "Détermine si les poids de plongée ignorent les joueurs en mode Créatif.");

        /* Ceruse */
        add("leadage.configuration.ceruseDuration", "Durée de la céruse (s)");
        add("leadage.configuration.ceruseDuration.tooltip", "Durée de l'effet Masquage appliqué par la céruse, en secondes.");
        add("leadage.configuration.ceruseCooldown", "Temps de recharge (s)");
        add("leadage.configuration.ceruseCooldown.tooltip", "Temps de recharge après utilisation de la céruse, en secondes.");
        add("leadage.configuration.ceruseAggroRange", "Portée d'aggro réduite");
        add("leadage.configuration.ceruseAggroRange.tooltip", "Distance maximale (en blocs) à laquelle les mobs gardent l'aggro sur un joueur masqué.");
        add("leadage.configuration.doesEmitParticles", "Émettre des particules");
        add("leadage.configuration.doesEmitParticles.tooltip", "Active ou désactive les particules de l'effet Masquage.");

        /* Salt */
        add("leadage.configuration.saltRadius", "Rayon du sel");
        add("leadage.configuration.saltRadius.tooltip", "Rayon (en blocs) dans lequel le sel de plomb transforme l'herbe et la terre labourée.");
        add("leadage.configuration.saltPercentage", "Chance de transformation (%)");
        add("leadage.configuration.saltPercentage.tooltip", "Pourcentage de blocs éligibles transformés par le sel de plomb.");

        /* Saturnism */
        add("leadage.configuration.saturnismCraft", "Saturnisme au craft/cuisson");
        add("leadage.configuration.saturnismCraft.tooltip", "Saturnisme gagné lors de la fabrication ou cuisson d'objets liés au plomb.");
        add("leadage.configuration.saturnismPassive", "Gain passif de saturnisme");
        add("leadage.configuration.saturnismPassive.tooltip", "Saturnisme gagné passivement chaque minute en portant du plomb.");
        add("leadage.configuration.saturnismFood", "Saturnisme (nourriture empoisonnée)");
        add("leadage.configuration.saturnismFood.tooltip", "Saturnisme gagné en mangeant de la nourriture empoisonnée au plomb.");
        add("leadage.configuration.saturnismSleep", "Perte de saturnisme au sommeil");
        add("leadage.configuration.saturnismSleep.tooltip", "Saturnisme perdu en dormant sans plomb sur soi.");
        add("leadage.configuration.saturnismSleepWithLead", "Perte au sommeil (avec plomb)");
        add("leadage.configuration.saturnismSleepWithLead.tooltip", "Saturnisme perdu en dormant tout en portant du plomb.");
        add("leadage.configuration.saturnismEffectThreshold", "Seuil de l'effet Saturnisme");
        add("leadage.configuration.saturnismEffectThreshold.tooltip", "Valeur de saturnisme requise pour déclencher l'effet Saturnisme.");

        /* Lead Tools */
        add("leadage.configuration.saturnismHit", "Saturnisme par coup");
        add("leadage.configuration.saturnismHit.tooltip", "Saturnisme infligé à un joueur frappé par un outil en plomb.");
        add("leadage.configuration.leadNauseaChance", "Chance de Nausée (%)");
        add("leadage.configuration.leadNauseaChance.tooltip", "Probabilité d'appliquer Nausée en frappant avec un outil en plomb.");
        add("leadage.configuration.leadPoisonChance", "Chance de Poison (%)");
        add("leadage.configuration.leadPoisonChance.tooltip", "Probabilité d'appliquer Poison en frappant avec un outil en plomb.");
        add("leadage.configuration.leadNauseaDuration", "Durée de Nausée (s)");
        add("leadage.configuration.leadNauseaDuration.tooltip", "Durée de l'effet Nausée appliqué par les outils en plomb, en secondes.");
        add("leadage.configuration.leadPoisonDuration", "Durée de Poison (s)");
        add("leadage.configuration.leadPoisonDuration.tooltip", "Durée de l'effet Poison appliqué par les outils en plomb, en secondes.");

        /* Radio */
        add("leadage.configuration.radioRange", "Portée de diffusion radio");
        add("leadage.configuration.radioRange.tooltip", "Portée (en blocs) dans laquelle une radio posée diffuse les messages.");
    }
}
