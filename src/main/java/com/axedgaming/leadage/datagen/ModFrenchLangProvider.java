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

        /* Complex Items & Tools */
        add(ModItems.LEAD_SALT.get(), "Sel de plomb");
        add(ModItems.CERUSE.get(), "Céruse");
        add(ModItems.DIVING_WEIGHT.get(), "Poids de plongée");
        add(ModItems.LEAD_PICKAXE.get(), "Pioche en plomb");
        add(ModItems.LEAD_AXE.get(), "Hache en plomb");
        add(ModItems.LEAD_SHOVEL.get(), "Pelle en plomb");
        add(ModItems.LEAD_SWORD.get(), "Épée en plomb");
        add(ModItems.LEAD_HOE.get(), "Houe en plomb");

        /* Lead Soldier */
        add(ModItems.INCOMPLETE_LEAD_SOLDIER_HEAD.get(), "Tête de soldat de plomb incomplète");
        add(ModBlocks.LEAD_SOLDIER_HEAD.get(), "Tête de soldat de plomb");
        add(ModItems.LEAD_SOLDIER_SPAWN_EGG.get(), "Œuf d'apparition de soldat de plomb");
        add("entity.leadage.lead_soldier", "Soldat de plomb");
        add("tooltip.leadage.soldier_head.summary",
                "§2Les §aSoldats de plomb §2sont de solides golems\ncapables d'accomplir plusieurs tâches.\nÉquipés d'une épée, ils §achassent les animaux\nproches§2, et §aattaquent les monstres §2lorsqu'ils\nportent une §atunique en cuir§2. Ils font aussi\nd'excellents §aconducteurs de train§2.");
        add("tooltip.leadage.soldier_head.place",
                "§7Placé sur un Bloc de plomb\n §2Crée un §aSoldat de plomb§2.");

        /* Effects */
        add("effect.leadage.masking", "Masquage");
        add("effect.leadage.saturnism", "Saturnisme");

        /* Tooltips */
        add("tooltip.leadage.hint", "§8Maintenez [§7Maj§8] pour le résumé");
        add("tooltip.leadage.hint_pressed", "§8Maintenez [§fMaj§8] pour le résumé");
        add("tooltip.leadage.when_used", "§7Lors de l'utilisation");
        add("tooltip.leadage.diving_weight.summary",
                "§2Permet de devenir §aplus lourd§2\nselon le nombre de poids de plongée transportés.\n\n§2Plus vous en portez, plus vous êtes lourd\njusqu'à§a %1$s §apoids de plongée§2.\n\n§2Permet de couler plus vite, réduire vos sauts\nou mieux contrôler vos déplacements\navec des jambières de plongée.");
        add("tooltip.leadage.diving_weight.when_held", "§7En inventaire");
        add("tooltip.leadage.diving_weight.effect", "§2Vous rend §aplus lourd§2.");
        add("tooltip.leadage.salt.summary",
                "§2Transforme l'§aHerbe en Terre\n§2et la §aTerre labourée en Terre stérile§2\ndans un rayon de §a%1$s §2blocs.\n§2Combiné avec §an'importe quelle nourriture,\n§2l'§aempoisonne au plomb");
        add("tooltip.leadage.ceruse.summary", "§2Utilisable sur vous ou sur un autre joueur");
        add("tooltip.leadage.ceruse.used",
                "§aBlanchit votre peau§2, §acache votre pseudo§2,\net §aréduit la portée de détection des mobs\nà %1$s §ablocs.\n§2Pendant §a%2$s§as");

        /* Saturnism wake-up messages */
        add("message.leadage.saturnism.none", "§aSaturnisme : §20");
        add("message.leadage.saturnism.low", "§aSaturnisme : §e%1$s");
        add("message.leadage.saturnism.mid", "§aSaturnisme : §6%1$s");
        add("message.leadage.saturnism.high", "§aSaturnisme : §c%1$s");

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

        /* Casing & Encased Blocks */
        add(ModBlocks.LEAD_CASING.get(), "Revêtement en plomb");
        add(ModBlocks.LEAD_ENCASED_FLUID_PIPE.get(), "Tuyau de fluide enrobé de plomb");
        add(ModBlocks.LEAD_ENCASED_SHAFT.get(), "Arbre enrobé de plomb");
        add(ModBlocks.LEAD_ENCASED_COGWHEEL.get(), "Roue dentée enrobée de plomb");
        add(ModBlocks.LEAD_ENCASED_LARGE_COGWHEEL.get(), "Grande roue dentée enrobée de plomb");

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

        /* Radio Blocks, Items & UI */
        add("block.leadage.radio", "Radio");
        add("block.leadage.radio_analyser", "Analyseur radio");
        add("block.leadage.diffusion_station", "Station de diffusion");
        add("item.leadage.portable_radio", "Radio portable");
        add("item.leadage.ticket", "Ticket");

        add("ui.leadage.validate", "Valider");
        add("ui.leadage.reset", "Réinitialiser");
        add("ui.leadage.ticket.edit", "Modifier le message");
        add("ui.leadage.ticket.input", "Message");
        add("ticket.no_message", "Aucun message");
        add("ticket.message", "Message : %s");
        add("ui.leadage.radio.frequency", "Fréquence radio");
        add("ui.leadage.radio.tuning", "Réglage radio");
        add("utils.leadage.analyser.set", "Analyseur réglé sur %s MHz");
        add("utils.leadage.portable_radio.set", "Radio portable réglée sur %s");
        add("utils.leadage.radio.set", "Radio réglée sur %s");
        add("utils.leadage.frequency", "Fréquence : %s");
        add("utils.leadage.only_receive", "Reçoit uniquement les messages.");
        add("utils.leadage.send", "Commence un message par ! pour l'envoyer.");
        add("chat.leadage.radio.empty", "§7[Radio] Message vide.");
        add("chat.leadage.radio.not_found", "§7[Radio] Aucune radio émettrice trouvée.");
        add("ui.leadage.analyser.all_formatting", "Ignorer la casse");
        add("ui.leadage.analyser.all_content", "Contient le texte");
        add("ui.leadage.diffusion.wait", "Att.");
        add("ui.leadage.diffusion.msg", "Msg");
        add("ui.leadage.diffusion.powered", "Alimenté");
        add("ui.leadage.diffusion.pulse", "Impulsion");
        add("ui.leadage.diffusion.powered_desc", "Attendre un signal Redstone actif");
        add("ui.leadage.diffusion.pulse_desc", "Attendre une nouvelle impulsion Redstone");
        add("ui.leadage.diffusion.sec", "sec");
        add("ui.leadage.diffusion.min", "min");
        add("ui.leadage.diffusion.add", "+ Ajouter");
        add("ui.leadage.diffusion.add_hint", "Ajouter une étape (max 4)");
        add("ui.leadage.diffusion.cycle_hint", "Clic/Molette : changer le type | Clic droit : supprimer");
        add("ui.leadage.diffusion.last_locked", "Délai final obligatoire (min 1s)");
        add("ui.leadage.diffusion.duration_hint", "Molette ou clic (1-60, Shift : +5)");
        add("ui.leadage.diffusion.unit_hint", "Clic ou molette pour basculer sec / min");
        add("ui.leadage.diffusion.empty", "Aucune action. Cliquez sur + Ajouter.");
        add("ui.leadage.diffusion.items", "Objets");
        add("ui.leadage.diffusion.rotating", "En rotation");
        add("ui.leadage.diffusion.no_rotation", "Aucune rotation");
        add("ui.leadage.diffusion.valid_items", "Objets à variables valides :");
        add("ui.leadage.diffusion.available_options", "Options disponibles :");
        add("diffusion.leadage.provider.clock", "Horloge");
        add("diffusion.leadage.provider.compass", "Boussole");
        add("diffusion.leadage.provider.weather", "Capteur météo");
    }
}
