package dragonshoard.forestry.apiculture.genetics;

import javax.annotation.Nullable;
import java.awt.Color;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Locale;

import net.minecraft.tags.BiomeTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.Tags;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeChromosome;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpeciesBuilder;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeMutationBuilder;
import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.genetics.AlleleSpeciesRegisterEvent;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.apiculture.items.ItemHoneyComb;
import dragonshoard.forestry.apiculture.items.ItemPollenCluster;
import dragonshoard.forestry.apiculture.genetics.alleles.AlleleEffects;
import dragonshoard.forestry.apiculture.items.EnumHoneyComb;
import dragonshoard.forestry.apiculture.items.EnumPollenCluster;
import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.genetics.alleles.AlleleHelper;
import dragonshoard.forestry.core.genetics.alleles.EnumAllele;

public enum BeeDefinition implements IBeeDefinition {

    /* HONEY BRANCH */
    FOREST(BeeBranchDefinition.HONEY, "nigrocincta", true, new Color(0x19d0ec), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.30f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWERING, EnumAllele.Flowering.SLOWER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FERTILITY, EnumAllele.Fertility.HIGH);
        }

        @Override
        protected void registerMutations() {
            // Found in hives.
        }
    },

    MEADOWS(BeeBranchDefinition.HONEY, "florea", true, new Color(0xef131e), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.30f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWERING, EnumAllele.Flowering.SLOWER);
        }

        @Override
        protected void registerMutations() {
            // Found in hives.
        }
    },

    COMMON(BeeBranchDefinition.HONEY, "cerana", true, new Color(0xb2b2b2), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.35f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
        }

        @Override
        protected void registerMutations() {
            for (BeeDefinition hiveBee0 : overworldHiveBees) {
                for (BeeDefinition hiveBee1 : overworldHiveBees) {
                    if (hiveBee0.ordinal() < hiveBee1.ordinal()) {
                        registerMutation(hiveBee0, hiveBee1, 15);
                    }
                }
            }
        }
    },

    CULTIVATED(BeeBranchDefinition.HONEY, "mellifera", true, new Color(0x5734ec), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.40f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.FAST);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.SHORTEST);
        }

        @Override
        protected void registerMutations() {
            for (BeeDefinition hiveBee : overworldHiveBees) {
                registerMutation(COMMON, hiveBee, 12);
            }
        }
    },

    /* NOBLE BRANCH */
    NOBLE(BeeBranchDefinition.NOBLE, "nobilis", false, new Color(0xec9a19), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.DRIPPING), 0.20f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.SHORT);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWERING, EnumAllele.Flowering.SLOW);
        }

        @Override
        protected void registerMutations() {
            registerMutation(COMMON, CULTIVATED, 10);
        }
    },

    MAJESTIC(BeeBranchDefinition.NOBLE, "regalis", true, new Color(0x7f0000), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.DRIPPING), 0.30f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.NORMAL);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.SHORTENED);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FERTILITY, EnumAllele.Fertility.MAXIMUM);
        }

        @Override
        protected void registerMutations() {
            registerMutation(NOBLE, CULTIVATED, 8);
        }
    },

    IMPERIAL(BeeBranchDefinition.NOBLE, "imperatorius", false, new Color(0xa3e02f), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.DRIPPING), 0.20f)
                    .addProduct(new ItemStack(ItemRegistration.ROYAL_JELLY.get()), 0.15f)
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.NORMAL);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectBeatific);
        }

        @Override
        protected void registerMutations() {
            registerMutation(NOBLE, MAJESTIC, 8);
        }
    },

    /* INDUSTRIOUS BRANCH */
    DILIGENT(BeeBranchDefinition.INDUSTRIOUS, "sedulus", false, new Color(0xc219ec), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STRINGY), 0.20f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.SHORT);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWERING, EnumAllele.Flowering.SLOW);
        }

        @Override
        protected void registerMutations() {
            registerMutation(COMMON, CULTIVATED, 10);
        }
    },

    UNWEARY(BeeBranchDefinition.INDUSTRIOUS, "assiduus", true, new Color(0x19ec5a), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STRINGY), 0.30f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.NORMAL);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.SHORTENED);
        }

        @Override
        protected void registerMutations() {
            registerMutation(DILIGENT, CULTIVATED, 8);
        }
    },

    INDUSTRIOUS(BeeBranchDefinition.INDUSTRIOUS, "industria", false, new Color(0xffffff), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STRINGY), 0.20f)
                    .addProduct(getPollenCluster(EnumPollenCluster.NORMAL), 0.15f)
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.NORMAL);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWERING, EnumAllele.Flowering.FAST);
        }

        @Override
        protected void registerMutations() {
            registerMutation(DILIGENT, UNWEARY, 8);
        }
    },

    /* HEROIC BRANCH */
    STEADFAST(BeeBranchDefinition.HEROIC, "legio", false, new Color(0x4d2b15), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.COCOA), 0.20f)
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.NORMAL);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.NEVER_SLEEPS, true);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.CAVE_DWELLING, true);
        }

        @Override
        protected void registerMutations() {
            // Only found in dungeon chests.
        }
    },

    VALIANT(BeeBranchDefinition.HEROIC, "centurio", true, new Color(0x626bdd), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.COCOA), 0.30f)
                    .addSpecialty(new ItemStack(Items.SUGAR), 0.15f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOW);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.LONG);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.NEVER_SLEEPS, true);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.CAVE_DWELLING, true);
        }

        @Override
        protected void registerMutations() {
            // Found rarely at random in other bees' hives.
        }
    },

    HEROIC(BeeBranchDefinition.HEROIC, "kraphti", false, new Color(0xb3d5e4), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.COCOA), 0.40f)
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOW);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.LONG);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.NEVER_SLEEPS, true);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.CAVE_DWELLING, true);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectHeroic);
        }

        @Override
        protected void registerMutations() {
            registerMutation(STEADFAST, VALIANT, 6)
                    .restrictBiomeType(BiomeTags.IS_FOREST);
        }
    },

    /* INFERNAL BRANCH */
    SINISTER(BeeBranchDefinition.INFERNAL, "caecus", false, new Color(0xb3d5e4), new Color(0x9a2323)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.SIMMERING), 0.45f)
                    .setTemperature(EnumTemperature.HELLISH)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.NORMAL);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectAggressive);
        }

        @Override
        protected void registerMutations() {
            for (BeeDefinition parent2 : EnumSet.of(MODEST, TROPICAL)) {
                registerMutation(CULTIVATED, parent2, 60)
                        .restrictBiomeType(BiomeTags.IS_NETHER);
            }
        }
    },

    FIENDISH(BeeBranchDefinition.INFERNAL, "diabolus", true, new Color(0xd7bee5), new Color(0x9a2323)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.SIMMERING), 0.55f)
                    .addProduct(ModuleCore.getItems().ash.getItemStack(), 0.15f)
                    .setTemperature(EnumTemperature.HELLISH)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.NORMAL);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.LONG);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectAggressive);
        }

        @Override
        protected void registerMutations() {
            for (BeeDefinition parent2 : EnumSet.of(CULTIVATED, MODEST, TROPICAL)) {
                registerMutation(SINISTER, parent2, 40)
                        .restrictBiomeType(BiomeTags.IS_NETHER);
            }
        }
    },

    DEMONIC(BeeBranchDefinition.INFERNAL, "draco", false, new Color(0xf4e400), new Color(0x9a2323)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.SIMMERING), 0.45f)
                    .addProduct(new ItemStack(Items.GLOWSTONE_DUST), 0.15f)
                    .setHasEffect()
                    .setTemperature(EnumTemperature.HELLISH)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.LONGER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectIgnition);
        }

        @Override
        protected void registerMutations() {
            registerMutation(SINISTER, FIENDISH, 25)
                    .restrictBiomeType(BiomeTags.IS_NETHER);
        }
    },

    /* AUSTERE BRANCH */
    MODEST(BeeBranchDefinition.AUSTERE, "modicus", false, new Color(0xc5be86), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.PARCHED), 0.20f)
                    .setTemperature(EnumTemperature.HOT)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.SHORT);
        }

        @Override
        protected void registerMutations() {
            // Found in hives.
        }
    },

    FRUGAL(BeeBranchDefinition.AUSTERE, "permodestus", true, new Color(0xe8dcb1), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.PARCHED), 0.30f)
                    .setTemperature(EnumTemperature.HOT)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.NORMAL);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.LONG);
        }

        @Override
        protected void registerMutations() {
            registerMutation(MODEST, SINISTER, 16)
                    .restrictTemperature(EnumTemperature.HOT, EnumTemperature.HELLISH)
                    .restrictHumidity(EnumHumidity.ARID);

            registerMutation(MODEST, FIENDISH, 10)
                    .restrictTemperature(EnumTemperature.HOT, EnumTemperature.HELLISH)
                    .restrictHumidity(EnumHumidity.ARID);
        }
    },

    AUSTERE(BeeBranchDefinition.AUSTERE, "correpere", false, new Color(0xfffac2), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.PARCHED), 0.20f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.POWDERY), 0.50f)
                    .setHasEffect()
                    .setTemperature(EnumTemperature.HOT)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWEST);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.LONGER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.TEMPERATURE_TOLERANCE, EnumAllele.Tolerance.DOWN_2);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectCreeper);
        }

        @Override
        protected void registerMutations() {
            registerMutation(MODEST, FRUGAL, 8)
                    .restrictTemperature(EnumTemperature.HOT, EnumTemperature.HELLISH)
                    .restrictHumidity(EnumHumidity.ARID);
        }
    },
    

    HAZARDOUS(BeeBranchDefinition.AUSTERE, "infensus", true, new Color(0xb06c28), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.SALTPETER), 0.12f)
                    .setTemperature(EnumTemperature.HOT)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWEST);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.LONGER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.TEMPERATURE_TOLERANCE, EnumAllele.Tolerance.DOWN_2);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectCreeper);
        }

        @Override
        protected void registerMutations() {
            registerMutation(AUSTERE, DESOLATE, 5);
        }
    },


    /* TROPICAL BRANCH */
    TROPICAL(BeeBranchDefinition.TROPICAL, "mendelia", false, new Color(0x378020), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.SILKY), 0.20f)
                    .setTemperature(EnumTemperature.WARM)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.SHORT);
        }

        @Override
        protected void registerMutations() {
            // Found in hives.
        }
    },

    EXOTIC(BeeBranchDefinition.TROPICAL, "darwini", true, new Color(0x304903), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.SILKY), 0.30f)
                    .setTemperature(EnumTemperature.WARM)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.NORMAL);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.LONG);
        }

        @Override
        protected void registerMutations() {
            registerMutation(AUSTERE, TROPICAL, 12);
        }
    },

    EDENIC(BeeBranchDefinition.TROPICAL, "humboldti", false, new Color(0x393d0d), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.SILKY), 0.20f)
                    .setHasEffect()
                    .setTemperature(EnumTemperature.WARM)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWEST);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.LONGER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.TEMPERATURE_TOLERANCE, EnumAllele.Tolerance.BOTH_2);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectExploration);
        }

        @Override
        protected void registerMutations() {
            registerMutation(EXOTIC, TROPICAL, 8);
        }
    },

    /* END BRANCH */
    ENDED(BeeBranchDefinition.END, "notchi", false, new Color(0xe079fa), new Color(0xd9de9e)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.MYSTERIOUS), 0.30f)
                    .setTemperature(EnumTemperature.COLD);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            // Found in hives.
        }
    },

    SPECTRAL(BeeBranchDefinition.END, "idolum", true, new Color(0xa98bed), new Color(0xd9de9e)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.MYSTERIOUS), 0.50f)
                    .setTemperature(EnumTemperature.COLD);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectReanimation);
        }

        @Override
        protected void registerMutations() {
            registerMutation(HERMITIC, ENDED, 4);
        }
    },

    PHANTASMAL(BeeBranchDefinition.END, "lemur", false, new Color(0xcc00fa), new Color(0xd9de9e)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.MYSTERIOUS), 0.40f)
                    .setHasEffect()
                    .setTemperature(EnumTemperature.COLD);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWEST);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.LONGEST);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectResurrection);
        }

        @Override
        protected void registerMutations() {
            registerMutation(SPECTRAL, ENDED, 2);
        }
    },

    /* FROZEN BRANCH */
    WINTRY(BeeBranchDefinition.FROZEN, "brumalis", false, new Color(0xa0ffc8), new Color(0xdaf5f3)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.FROZEN), 0.30f)
                    .setTemperature(EnumTemperature.ICY);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.SHORT);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FERTILITY, EnumAllele.Fertility.MAXIMUM);
        }

        @Override
        protected void registerMutations() {
            // Found in hives.
        }
    },

    ICY(BeeBranchDefinition.FROZEN, "coagulis", true, new Color(0xa0ffff), new Color(0xdaf5f3)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.FROZEN), 0.20f)
                    .addProduct(ModuleCore.getItems().craftingMaterial.getIceShard(1), 0.20f)
                    .setTemperature(EnumTemperature.ICY);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOW);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.SHORT);
        }

        @Override
        protected void registerMutations() {
            registerMutation(INDUSTRIOUS, WINTRY, 12)
                    .restrictTemperature(EnumTemperature.ICY, EnumTemperature.COLD);
        }
    },

    GLACIAL(BeeBranchDefinition.FROZEN, "glacialis", false, new Color(0xefffff), new Color(0xdaf5f3)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.FROZEN), 0.20f)
                    .addProduct(ModuleCore.getItems().craftingMaterial.getIceShard(1), 0.40f)
                    .setTemperature(EnumTemperature.ICY)
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.SHORT);
        }

        @Override
        protected void registerMutations() {
            registerMutation(ICY, WINTRY, 8)
                    .restrictTemperature(EnumTemperature.ICY, EnumTemperature.COLD);
        }
    },

    /* VENGEFUL BRANCH */
    VINDICTIVE(BeeBranchDefinition.VENGEFUL, "ultio", false, new Color(0xeafff3), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.IRRADIATED), 0.25f)
                    .setIsNotCounted();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.NORMAL);
        }

        @Override
        protected void registerMutations() {
            registerMutation(MONASTIC, DEMONIC, 4).setIsSecret();
        }
    },

    VENGEFUL(BeeBranchDefinition.VENGEFUL, "punire", false, new Color(0xc2de00), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.IRRADIATED), 0.40f)
                    .setIsNotCounted();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.NORMAL);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.LONGER);
        }

        @Override
        protected void registerMutations() {
            registerMutation(DEMONIC, VINDICTIVE, 8).setIsSecret();
            registerMutation(MONASTIC, VINDICTIVE, 8).setIsSecret();
        }
    },

    AVENGING(BeeBranchDefinition.VENGEFUL, "hostimentum", false, new Color(0xddff00), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.IRRADIATED), 0.40f)
                    .setHasEffect()
                    .setIsNotCounted();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWEST);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.LONGEST);
        }

        @Override
        protected void registerMutations() {
            registerMutation(VENGEFUL, VINDICTIVE, 4);
        }
    },

    /* FESTIVE BRANCH */
    LEPORINE(BeeBranchDefinition.FESTIVE, "lepus", false, new Color(0xfeff8f), new Color(0x3cd757)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.SILKY), 0.30f)
                    .addProduct(new ItemStack(Items.EGG), 0.10f)
                    .setHasEffect()
                    .setIsNotCounted();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectFestiveEaster);
        }

        @Override
        protected void registerMutations() {
            registerMutation(MEADOWS, FOREST, 10)
                    .restrictDateRange(3, 29, 4, 15)
                    .setIsSecret();
        }

        @Override
        protected boolean isSecret() {
            return true;
        }
    },
    
    MERRY(BeeBranchDefinition.FESTIVE, "feliciter", false, new Color(0xffffff), new Color(0xd40000)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.FROZEN), 0.30f)
                    .addProduct(ModuleCore.getItems().craftingMaterial.getIceShard(1), 0.20f)
                    .setTemperature(EnumTemperature.ICY)
                    .setHasEffect()
                    .setIsNotCounted();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.NEVER_SLEEPS, true);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectSnowing);
        }

        @Override
        protected void registerMutations() {
            registerMutation(WINTRY, FOREST, 10)
                    .restrictDateRange(12, 21, 12, 27)
                    .setIsSecret();
        }

        @Override
        protected boolean isSecret() {
            return true;
        }
    },

    TIPSY(BeeBranchDefinition.FESTIVE, "ebrius", false, new Color(0xffffff), new Color(0xc219ec)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.FROZEN), 0.30f)
                    .addProduct(ModuleCore.getItems().craftingMaterial.getIceShard(1), 0.20f)
                    .setTemperature(EnumTemperature.ICY)
                    .setHasEffect()
                    .setIsNotCounted();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.NEVER_SLEEPS, true);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectDrunkard);
        }

        @Override
        protected void registerMutations() {
            registerMutation(WINTRY, MEADOWS, 10)
                    .restrictDateRange(12, 27, 1, 2)
                    .setIsSecret();
        }

        @Override
        protected boolean isSecret() {
            return true;
        }
    },

    TRICKY(BeeBranchDefinition.FESTIVE, "libita", false, new Color(0x49413B), new Color(0xFF6A00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.40f)
                    .addProduct(new ItemStack(Items.COOKIE), 0.15f)
                    .addSpecialty(new ItemStack(Items.SKELETON_SKULL), 0.02f)
                    .addSpecialty(new ItemStack(Items.ZOMBIE_HEAD), 0.02f)
                    .addSpecialty(new ItemStack(Items.PLAYER_HEAD), 0.02f)
                    .addSpecialty(new ItemStack(Items.CREEPER_HEAD), 0.02f)
                    .setHasEffect()
                    .setIsNotCounted();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.NEVER_SLEEPS, true);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.TOLERATES_RAIN, true);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWER_PROVIDER, EnumAllele.Flowers.GOURD);
        }

        @Override
        protected void registerMutations() {
            registerMutation(SINISTER, COMMON, 10)
                    .restrictDateRange(10, 15, 11, 3)
                    .setIsSecret();
        }

        @Override
        protected boolean isSecret() {
            return true;
        }
    },

    /* AGRARIAN BRANCH */
    RURAL(BeeBranchDefinition.AGRARIAN, "rustico", false, new Color(0xfeff8f), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.WHEATEN), 0.20f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(MEADOWS, DILIGENT, 12)
                    .restrictBiomeType(Tags.Biomes.IS_PLAINS);
        }
    },

    FARMERLY(BeeBranchDefinition.AGRARIAN, "arator", true, new Color(0xD39728), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.WHEATEN), 0.27f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOW);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.TERRITORY, EnumAllele.Territory.LARGE);
        }

        @Override
        protected void registerMutations() {
            registerMutation(RURAL, UNWEARY, 10)
                    .restrictBiomeType(Tags.Biomes.IS_PLAINS);
        }
    },

    AGRARIAN(BeeBranchDefinition.AGRARIAN, "arator", true, new Color(0xFFCA75), new Color(0xFFE047)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.WHEATEN), 0.35f)
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOW);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.HUMIDITY_TOLERANCE, EnumAllele.Tolerance.BOTH_2);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectFertile);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.TERRITORY, EnumAllele.Territory.LARGE);
        }

        @Override
        protected void registerMutations() {
            registerMutation(FARMERLY, INDUSTRIOUS, 6)
                    .restrictBiomeType(Tags.Biomes.IS_PLAINS);
        }
    },
    

    GROWING(BeeBranchDefinition.AGRARIAN, "tyrelli", true, new Color(0x5bebd8), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.35f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FERTILITY, EnumAllele.Fertility.HIGH);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWERING, EnumAllele.Flowering.AVERAGE);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWER_PROVIDER, BeeFlowerProvider.LEAVES);
        }

        @Override
        protected void registerMutations() {
            registerMutation(FOREST, DILIGENT, 10);
        }
    },

    FARM(BeeBranchDefinition.AGRARIAN, "ager", true, new Color(0x75db60), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.WHEATEN), 0.30f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.SEED), 0.10f);
        }
        
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(FARMERLY, MEADOWS, 10);
        }
    },

    THRIVING(BeeBranchDefinition.AGRARIAN, "thriva", true, new Color(0x34e37d), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.35f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FERTILITY, EnumAllele.Fertility.HIGH);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWERING, EnumAllele.Flowering.FAST);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWER_PROVIDER, BeeFlowerProvider.LEAVES);
        }

        @Override
        protected void registerMutations() {
            registerMutation(UNWEARY, GROWING, 10);
        }
    },

    BLOOMING(BeeBranchDefinition.AGRARIAN, "blooma", true, new Color(0x0abf34), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.35f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FERTILITY, EnumAllele.Fertility.HIGH);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWERING, EnumAllele.Flowering.FASTEST);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWER_PROVIDER, BeeFlowerProvider.SAPLING);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT,
                    AlleleHelper.getAllele(BeeEffect.BONEMEAL_SAPLING.getUID()));
        }

        @Override
        protected void registerMutations() {
            registerMutation(INDUSTRIOUS, THRIVING, 8);
        }
    },


    SWEET(BeeBranchDefinition.SACCHARINE, "mellitus", true, new Color(0xfc51f1), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.40f)
                    .addProduct(new ItemStack(Items.SUGAR), 0.10f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }
        @Override
        protected void registerMutations() {
            registerMutation(VALIANT, DILIGENT, 15);
        }
    },

    SUGAR(BeeBranchDefinition.SACCHARINE, "dulcis", true, new Color(0xe6d3e0), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.40f)
                    .addProduct(new ItemStack(Items.SUGAR), 0.20f);
        }
        
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(RURAL, SWEET, 15);
        }
    },

    RIPENING(BeeBranchDefinition.SACCHARINE, "ripa", true, new Color(0xb2c75d), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.30f)
                    .addProduct(new ItemStack(Items.SUGAR), 0.10f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.FRUIT), 0.10f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWER_PROVIDER, BeeFlowerProvider.FRUIT);
        }

        @Override
        protected void registerMutations() {
            registerMutation(SWEET, GROWING, 5);
        }
    },

    FRUIT(BeeBranchDefinition.SACCHARINE, "pomum", true, new Color(0xdb5876), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.30f)
                    .addProduct(new ItemStack(Items.SUGAR), 0.15f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.FRUIT), 0.20f)
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT,
                    AlleleHelper.getAllele(BeeEffect.BONEMEAL_FRUIT.getUID()));
        }

        @Override
        protected void registerMutations() {
            registerMutation(SWEET, THRIVING, 5);
        }
    },
    

    ALCOHOL(BeeBranchDefinition.FARMING, "vinum", false, new Color(0xe88a61), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.WHEATEN), 0.30f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.ALCOHOL), 0.10f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectDrunkard);
        }

        @Override
        protected void registerMutations() {
            registerMutation(FARMERLY, MEADOWS, 10);
        }
    },

    MILK(BeeBranchDefinition.FARMING, "lacteus", true, new Color(0xe3e8e8), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.WHEATEN), 0.30f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.MILK), 0.10f);
        }
        
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(FARMERLY, WATER, 10);
        }
    },

    COFFEE(BeeBranchDefinition.FARMING, "arabica", true, new Color(0x8c5e30), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.WHEATEN), 0.30f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.COFFEE), 0.08f);
        }
        
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(FARMERLY, TROPICAL, 10);
        }
    },

    CITRUS(BeeBranchDefinition.FARMING, "citrus", true, new Color(0xE8A317), new Color(0xF5E65C)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.WHEATEN), 0.30f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.CITRUS), 0.10f);
        }
        
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(FRUIT, FARM, 5);
            registerMutation(FRUIT, RIPENING, 5);
        }
    },

    SWAMP(BeeBranchDefinition.BOGGY, "paludis", true, new Color(0x356933), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.MOSSY), 0.30f)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT,
                    AlleleHelper.getAllele(BeeEffect.SLOW.getUID()));
        }

        @Override
        protected void registerMutations() {
            registerMutation(MIRY, WATER, 10);
        }
    },

    FUNGAL(BeeBranchDefinition.BOGGY, "boletus", true, new Color(0xd16200), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.MOSSY), 0.30f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.FUNGAL), 0.15f)
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT,
                    AlleleHelper.getAllele(BeeEffect.BONEMEAL_MUSHROOM.getUID()));
        }

        @Override
        protected void registerMutations() {
            registerMutation(BOGGY, MIRY, 8);
            registerMutation(BOGGY, SWAMP, 8);
        }
    },



    /* BOGGY BRANCH */
    MARSHY(BeeBranchDefinition.BOGGY, "adorasti", true, new Color(0x546626), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.MOSSY), 0.30f)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            // Found in hives.
        }
    },

    MIRY(BeeBranchDefinition.BOGGY, "humidium", true, new Color(0x92AF42), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.MOSSY), 0.36f)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FERTILITY, EnumAllele.Fertility.MAXIMUM);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.TOLERATES_RAIN, true);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.NEVER_SLEEPS, true);
        }

        @Override
        protected void registerMutations() {
            registerMutation(MARSHY, NOBLE, 15)
                    .restrictTemperature(EnumTemperature.WARM)
                    .restrictHumidity(EnumHumidity.DAMP);
        }
    },

    BOGGY(BeeBranchDefinition.BOGGY, "paluster", true, new Color(0x698948), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.MOSSY), 0.39f)
                    .addSpecialty(ModuleCore.getItems().peat.getItemStack(), 0.08f)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.TOLERATES_RAIN, true);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.NEVER_SLEEPS, true);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectMycophilic);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.TERRITORY, EnumAllele.Territory.LARGER);
        }

        @Override
        protected void registerMutations() {
            registerMutation(MARSHY, MIRY, 9)
                    .restrictTemperature(EnumTemperature.WARM)
                    .restrictHumidity(EnumHumidity.DAMP);
        }
    },

    /* MONASTIC BRANCH */
    MONASTIC(BeeBranchDefinition.MONASTIC, "monachus", false, new Color(0x42371c), new Color(0xfff7b6)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.WHEATEN), 0.30f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.MELLOW), 0.10f)
                    .setJubilanceProvider(new JubilanceProviderHermit());
        }

        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            // Can only be bought from Apiarist Villagers.
        }
    },

    SECLUDED(BeeBranchDefinition.MONASTIC, "contractus", true, new Color(0x7b6634), new Color(0xfff7b6)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addSpecialty(getHoneyComb(EnumHoneyComb.MELLOW), 0.20f)
                    .setJubilanceProvider(new JubilanceProviderHermit());
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWERING, EnumAllele.Flowering.FASTEST);
        }

        @Override
        protected void registerMutations() {
            registerMutation(MONASTIC, AUSTERE, 12);
        }
    },

    HERMITIC(BeeBranchDefinition.MONASTIC, "anachoreta", false, new Color(0xffd46c), new Color(0xfff7b6)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addSpecialty(getHoneyComb(EnumHoneyComb.MELLOW), 0.20f)
                    .setJubilanceProvider(new JubilanceProviderHermit())
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWERING, EnumAllele.Flowering.FASTEST);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT, AlleleEffects.effectRepulsion);
        }

        @Override
        protected void registerMutations() {
            registerMutation(MONASTIC, SECLUDED, 8);
        }
    },
    

    /* BARREN BRANCH */
    ARID(BeeBranchDefinition.BARREN, "aridus", true, new Color(0xbee854), new Color(0xcbe374)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.BARREN), 0.30f)
                    .setTemperature(EnumTemperature.HOT)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FERTILITY, EnumAllele.Fertility.NORMAL);
        }

        @Override
        protected void registerMutations() {
            registerMutation(MEADOWS, FRUGAL, 10);
            registerMutation(FOREST, FRUGAL, 10);
        }
    },

    BARREN(BeeBranchDefinition.BARREN, "infelix", true, new Color(0xe0d263), new Color(0xcbe374)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.BARREN), 0.30f)
                    .setTemperature(EnumTemperature.HOT)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(COMMON, ARID, 10);
        }
    },

    DESOLATE(BeeBranchDefinition.BARREN, "desolo", false, new Color(0xd1b890), new Color(0xcbe374)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.BARREN), 0.30f)
                    .setTemperature(EnumTemperature.HOT)
                    .setHumidity(EnumHumidity.ARID)
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.NEVER_SLEEPS, true);
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.EFFECT,
                    AlleleHelper.getAllele(BeeEffect.HUNGER.getUID()));
        }

        @Override
        protected void registerMutations() {
            registerMutation(ARID, BARREN, 10);
        }
    },

    DECOMPOSING(BeeBranchDefinition.BARREN, "aegrus", true, new Color(0x523711), new Color(0xffffff)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.BARREN), 0.30f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.COMPOST), 0.08f)
                    .setTemperature(EnumTemperature.HOT)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(MARSHY, BARREN, 15);
        }
    },

    MULCH(BeeBranchDefinition.BARREN, "mulch", true, new Color(0x66513A), new Color(0xA18A62)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.MULCH), 0.10f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(DECOMPOSING, FARM, 5);
        }
    },

    GNAWING(BeeBranchDefinition.BARREN, "apica", true, new Color(0xe874b0), new Color(0xcbe374)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.BARREN), 0.25f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.SAWDUST), 0.25f)
                    .setTemperature(EnumTemperature.HOT)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(template, EnumBeeChromosome.FLOWER_PROVIDER,
                    AlleleHelper.getAllele(BeeFlowerProvider.WOOD.getUID()));
        }

        @Override
        protected void registerMutations() {
            registerMutation(FOREST, BARREN, 15);
        }
    },

    PULP(BeeBranchDefinition.BARREN, "pulpa", true, new Color(0x9C744B), new Color(0xD9C39A)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.PULP), 0.10f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(GNAWING, GROWING, 5);
        }
    },
    
    ROTTEN(BeeBranchDefinition.HOSTILE, "caries", true,
            new Color(0xbfe0b6), new Color(0xcbe374)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.BARREN), 0.30f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.ROTTEN), 0.10f)
                    .setTemperature(EnumTemperature.HOT)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.EFFECT,
                    AlleleHelper.getAllele(BeeEffect.SPAWN_ZOMBIE.getUID())
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(MEADOWS, DESOLATE, 15);
        }
    },

    BONE(BeeBranchDefinition.HOSTILE, "os", true,
            new Color(0xe9ede8), new Color(0xcbe374)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.BARREN), 0.30f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.BONE), 0.10f)
                    .setTemperature(EnumTemperature.HOT)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.EFFECT,
                    AlleleHelper.getAllele(BeeEffect.SPAWN_SKELETON.getUID())
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(FOREST, DESOLATE, 15);
        }
    },

    CREEPER(BeeBranchDefinition.HOSTILE, "erepo", true,
            new Color(0x2ce615), new Color(0xcbe374)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.BARREN), 0.30f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.POWDERY), 0.08f)
                    .setTemperature(EnumTemperature.HOT)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.EFFECT,
                    AlleleHelper.getAllele(BeeEffect.SPAWN_CREEPER.getUID())
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(MODEST, DESOLATE, 15);
        }
    },
    
    ROCK(BeeBranchDefinition.ROCKY, "saxum", true,
            new Color(0xa8a8a8), new Color(0x999999)) {
    	
    	@Override
    	protected void registerMutations() {
    	    // No mutations. Basalt is obtained through other means.
    	}
    	@Override
    	protected void setAlleles(IAllele[] template) {
    	}
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.30f);
        }
    },

    STONE(BeeBranchDefinition.ROCKY, "lapis", false,
            new Color(0x757575), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.30f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(DILIGENT, ROCK, 12);
        }
    },

    GRANITE(BeeBranchDefinition.ROCKY, "granum", true,
            new Color(0x695555), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.30f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.TEMPERATURE_TOLERANCE,
                    EnumAllele.Tolerance.BOTH_2
            );
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.HUMIDITY_TOLERANCE,
                    EnumAllele.Tolerance.BOTH_2
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(UNWEARY, STONE, 10);
        }
    },

    MINERAL(BeeBranchDefinition.ROCKY, "minerale", true,
            new Color(0x6e757d), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.30f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.TEMPERATURE_TOLERANCE,
                    EnumAllele.Tolerance.BOTH_2
            );
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.HUMIDITY_TOLERANCE,
                    EnumAllele.Tolerance.BOTH_2
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(INDUSTRIOUS, GRANITE, 6);
        }
    },
    
    COPPER(BeeBranchDefinition.METALLIC, "cuprous", true,
            new Color(0xd16308), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
                    .addSpecialty(new ItemStack(Items.COPPER_INGOT), 0.06f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.COPPER), 0.06f);
        }
        
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(WINTRY, MINERAL, 5);
            registerMutation(MODEST, MINERAL, 5);
        }
    },

    TIN(BeeBranchDefinition.METALLIC, "stannus", true,
            new Color(0xbdb1bd), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
            .addSpecialty(getHoneyComb(EnumHoneyComb.TIN), 0.06f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(MARSHY, MINERAL, 5);
            registerMutation(TROPICAL, MINERAL, 5);
        }
    },

    IRON(BeeBranchDefinition.METALLIC, "ferrous", false,
            new Color(0xa87058), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
                    .addSpecialty(new ItemStack(Items.IRON_INGOT), 0.05f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.IRON), 0.05f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(MEADOWS, MINERAL, 5);
            registerMutation(FOREST, MINERAL, 5);
        }
    },

    LEAD(BeeBranchDefinition.METALLIC, "plumbous", true,
            new Color(0xad8bab), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
            .addSpecialty(getHoneyComb(EnumHoneyComb.LEAD), 0.05f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(MEADOWS, MINERAL, 5);
            registerMutation(MODEST, MINERAL, 5);
        }
    },

    ZINC(BeeBranchDefinition.METALLIC2, "spelta", true,
            new Color(0xedebff), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
            .addSpecialty(getHoneyComb(EnumHoneyComb.ZINC), 0.05f);
        }
        
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(WINTRY, MINERAL, 5);
            registerMutation(TROPICAL, MINERAL, 5);
        }
    },

    TITANIUM(BeeBranchDefinition.METALLIC2, "titania", true,
            new Color(0xb0aae3), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
            .addSpecialty(getHoneyComb(EnumHoneyComb.TITANIUM), 0.02f);
        }
        
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(CULTIVATED, MINERAL, 3);
        }
    },

    TUNGSTATE(BeeBranchDefinition.METALLIC2, "wolfram", true,
            new Color(0x131214), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
            .addSpecialty(getHoneyComb(EnumHoneyComb.TUNGSTEN), 0.01f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(COMMON, MINERAL, 3);
        }
    },

    NICKEL(BeeBranchDefinition.METALLIC2, "claro", true,
            new Color(0xffdefc), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
            .addSpecialty(getHoneyComb(EnumHoneyComb.NICKEL), 0.05f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(FOREST, MINERAL, 5);
            registerMutation(MARSHY, MINERAL, 5);
        }
    },
    
    ELECTRUM(BeeBranchDefinition.ALLOY, "electrum", true, new Color(0xC5A45B), new Color(0xF0D878)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.ELECTRUM), 0.06f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(GOLD, SILVER, 5);
        }
    },

    INVAR(BeeBranchDefinition.ALLOY, "invarius", true, new Color(0x77766E), new Color(0xB0AA9A)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.INVAR), 0.06f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(IRON, NICKEL, 5);
        }
    },

    BRONZE(BeeBranchDefinition.ALLOY, "aeneus", true, new Color(0x8C552D), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.BRONZE), 0.06f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(COPPER, TIN, 5);
        }
    },

    BRASS(BeeBranchDefinition.ALLOY, "orichalcum", true, new Color(0xB5A642), new Color(0xD5B56A)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.BRASS), 0.06f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(COPPER, ZINC, 5);
        }
    },

    STEEL(BeeBranchDefinition.ALLOY, "chalybs", true, new Color(0x686868), new Color(0xA9A9A9)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.STEEL), 0.06f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(IRON, COAL, 5);
        }
    },

    
    GOLD(BeeBranchDefinition.PRECIOUS, "aureus", true,
            new Color(0xe6cc0b), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
            .addSpecialty(getHoneyComb(EnumHoneyComb.GOLD), 0.02f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(MAJESTIC, IRON, 2);
            registerMutation(MAJESTIC, COPPER, 2);
            registerMutation(MAJESTIC, NICKEL, 2);
            registerMutation(MAJESTIC, TUNGSTATE, 2);
        }
    },

    SILVER(BeeBranchDefinition.PRECIOUS, "argentus", false,
            new Color(0x43455b), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
            .addSpecialty(getHoneyComb(EnumHoneyComb.SILVER), 0.02f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(MAJESTIC, ZINC, 2);
            registerMutation(MAJESTIC, TIN, 2);
            registerMutation(MAJESTIC, LEAD, 2);
            registerMutation(MAJESTIC, TITANIUM, 2);
        }
    },

    PLATINUM(BeeBranchDefinition.PRECIOUS, "platina", false,
            new Color(0xdbdbdb), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
            .addSpecialty(getHoneyComb(EnumHoneyComb.PLATINUM), 0.01f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(GOLD, SILVER, 2);
        }
    },
    
    LAPIS(BeeBranchDefinition.MINERAL, "lazuli", true,
            new Color(0x3d2cdb), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
            .addSpecialty(getHoneyComb(EnumHoneyComb.LAPIS), 0.05f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(WATER, MINERAL, 5);
        }
    },

    EMERALD(BeeBranchDefinition.GEMSTONE, "emerala", true,
            new Color(0x1cff03), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
            .addSpecialty(getHoneyComb(EnumHoneyComb.EMERALD), 0.04f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(FOREST, LAPIS, 5);
        }
    },

    RUBY(BeeBranchDefinition.GEMSTONE, "ruba", true,
            new Color(0xd60000), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
            .addSpecialty(getHoneyComb(EnumHoneyComb.RUBY), 0.03f);
        }
        
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(MODEST, LAPIS, 5);
        }
    },

    SAPPHIRE(BeeBranchDefinition.GEMSTONE, "saphhira", true,
            new Color(0x0a47ff), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
        	.addSpecialty(getHoneyComb(EnumHoneyComb.SAPPHIRE), 0.03f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(WATER, LAPIS, 5);
        }
    },

    DIAMOND(BeeBranchDefinition.GEMSTONE, "diama", true,
            new Color(0x7fbdfa), new Color(0x999999)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
        	.addSpecialty(getHoneyComb(EnumHoneyComb.DIAMOND), 0.01f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(CULTIVATED, LAPIS, 5);
        }
    },
    
    ANCIENT(BeeBranchDefinition.HISTORIC, "antiquus", true,
            new Color(0xf2db8f), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.30f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(NOBLE, DILIGENT, 10);
        }
    },

    PRIMEVAL(BeeBranchDefinition.HISTORIC, "priscus", true,
            new Color(0xb3a67b), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.30f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.LIFESPAN,
                    EnumAllele.Lifespan.LONG
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(SECLUDED, ANCIENT, 8);
        }
    },

    PREHISTORIC(BeeBranchDefinition.HISTORIC, "pristinus", false,
            new Color(0x6e5a40), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.30f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.LIFESPAN,
                    EnumAllele.Lifespan.LONGER
            );
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.FERTILITY,
                    EnumAllele.Fertility.LOW
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(PRIMEVAL, ANCIENT, 8);
        }
    },

    RELIC(BeeBranchDefinition.HISTORIC, "sapiens", true,
            new Color(0x4d3e16), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.30f)
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.LIFESPAN,
                    EnumAllele.Lifespan.LONGEST
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(IMPERIAL, PREHISTORIC, 8);
        }
    },

    COAL(BeeBranchDefinition.FOSSILIZED, "carbo", true,
            new Color(0x7a7648), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.COAL), 0.08f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(PRIMEVAL, GROWING, 8);
            registerMutation(RURAL, PRIMEVAL, 8);
        }
    },

    RESIN(BeeBranchDefinition.FOSSILIZED, "lacrima", false,
            new Color(0xa6731b), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.20f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.RESIN), 0.05f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(MIRY, PRIMEVAL, 8);
        }
    },
    
    DISTILLED(BeeBranchDefinition.REFINED, "distilli", false,
            new Color(0x356356), new Color(0xffdc16)) {
    	@Override
    	protected void registerMutations() {
    	    // No mutations. Basalt is obtained through other means.
    	}
    	@Override
    	protected void setAlleles(IAllele[] template) {
    	}
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.10f);
        }
    },

    CREOSOTE(BeeBranchDefinition.REFINED, "creosota", true,
            new Color(0x979e13), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
            .addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.10f)
            .addSpecialty(getHoneyComb(EnumHoneyComb.CREOSOTE), 0.07f)
            .setHasEffect();
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(DISTILLED, COAL, 8);
        }
    },

    LATEX(BeeBranchDefinition.REFINED, "latex", true,
            new Color(0x494a3e), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
            .addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.10f)
            .addSpecialty(getHoneyComb(EnumHoneyComb.LATEX), 0.05f)
            .setHasEffect();
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(DISTILLED, RESIN, 8);
        }
    },
    
    WATER(BeeBranchDefinition.AQUATIC, "aqua", true,
            new Color(0x94a2ff), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.30f)
                    .setHumidity(EnumHumidity.DAMP);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }
        @Override
        protected void registerMutations() {
            // No mutations. Basalt is obtained through other means.
        }
        

        @Override
        protected boolean isSecret() {
            return false;
        }
    },

    RIVER(BeeBranchDefinition.AQUATIC, "flumen", true,
            new Color(0x83b3d4), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.30f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.CLAY), 0.20f)
                    .setHumidity(EnumHumidity.DAMP);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(DILIGENT, WATER, 10)
                    .restrictBiomeType(BiomeTags.IS_RIVER);
        }
    },

    OCEAN(BeeBranchDefinition.AQUATIC, "mare", false,
            new Color(0x1d2ead), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.30f)
                    .setHumidity(EnumHumidity.DAMP);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(DILIGENT, WATER, 10)
                    .restrictBiomeType(BiomeTags.IS_OCEAN);
        }
    },

    INK(BeeBranchDefinition.AQUATIC, "atramentum", true,
            new Color(0x0e1447), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.30f)
                    .addSpecialty(new ItemStack(Items.WHITE_DYE), 0.10f)
                    .setHumidity(EnumHumidity.DAMP);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(BLACK, OCEAN, 8);
        }
    },
    
    /* CLASSICAL BRANCH */
    MARBLE(BeeBranchDefinition.CLASSICAL, "marbla", true,
            new Color(0xd6c9cf), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(
                    getHoneyComb(EnumHoneyComb.HONEY), 0.30f);
        }
        
        @Override
        protected void setAlleles(IAllele[] template) {
        }
        
        @Override
        protected void registerMutations() {
            // No mutations. Basalt is obtained through other means.
        }
        

        @Override
        protected boolean isSecret() {
            return false;
        }
    },

    ROMAN(BeeBranchDefinition.CLASSICAL, "roman", true,
            new Color(0xad8bb0), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(
                    getHoneyComb(EnumHoneyComb.HONEY), 0.30f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(MARBLE, HEROIC, 10);
        }
    },

    GREEK(BeeBranchDefinition.CLASSICAL, "greco", false,
            new Color(0x854c8a), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(
                    getHoneyComb(EnumHoneyComb.HONEY), 0.30f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(ROMAN, MARBLE, 8);
        }
    },

    CLASSICAL(BeeBranchDefinition.CLASSICAL, "classica", false,
            new Color(0x831d8c), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.30f)
                    .addSpecialty(
                            new ItemStack(ItemRegistration.ROYAL_JELLY.get()),
                            0.25f)
                    .setHasEffect();
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(GREEK, ROMAN, 8);
        }
    },
    
    /* VOLCANIC BRANCH */
    BASALT(BeeBranchDefinition.VOLCANIC, "aceri", true,
            new Color(0x8c6969), new Color(0x9a2323)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.SIMMERING), 0.25f)
                    .setNocturnal()
                    .setTemperature(EnumTemperature.HELLISH)
                    .setHumidity(EnumHumidity.ARID);
        }
        

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.EFFECT,
                    AlleleEffects.effectAggressive);
        }
        
        @Override
        protected void registerMutations() {
            // No mutations. Basalt is obtained through other means.
        }

        @Override
        protected boolean isSecret() {
            return false;
        }
    },

    TEMPERED(BeeBranchDefinition.VOLCANIC, "iratus", false,
            new Color(0x8a4848), new Color(0x9a2323)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.SIMMERING), 0.25f)
                    .setNocturnal()
                    .setTemperature(EnumTemperature.HELLISH)
                    .setHumidity(EnumHumidity.ARID);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(FIENDISH, BASALT, 30)
                    .restrictBiomeType(BiomeTags.IS_NETHER);
        }
    },

    VOLCANIC(BeeBranchDefinition.VOLCANIC, "volcano", true,
            new Color(0x4d0c0c), new Color(0x9a2323)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.SIMMERING), 0.25f)
                    .setNocturnal()
                    .addSpecialty(getHoneyComb(EnumHoneyComb.BLAZE), 0.10f)
                    .setTemperature(EnumTemperature.HELLISH)
                    .setHumidity(EnumHumidity.ARID)
                    .setHasEffect();
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(DEMONIC, TEMPERED, 20)
                    .restrictBiomeType(BiomeTags.IS_NETHER);
        }
    },

    GLOWSTONE(BeeBranchDefinition.VOLCANIC, "glowia", true,
            new Color(0xe0c61b), new Color(0x9a2323)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.GLOWSTONE), 0.15f)
                    .setNocturnal()
                    .setTemperature(EnumTemperature.HELLISH)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.EFFECT,
                    AlleleEffects.effectAggressive);
        }

        @Override
        protected void registerMutations() {
            registerMutation(TEMPERED, EXCITED, 5);
        }
    },
    
    /* VIRULENT BRANCH */
    MALICIOUS(BeeBranchDefinition.VIRULENT, "acerbus", true,
            new Color(0x782a77), new Color(0x069764)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.SILKY), 0.25f)
                    .setHumidity(EnumHumidity.DAMP)
                    .setTemperature(EnumTemperature.WARM);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(BeeDefinition.SINISTER, BeeDefinition.TROPICAL, 10);
        }
    },

    INFECTIOUS(BeeBranchDefinition.VIRULENT, "contagio", true,
            new Color(0xb82eb5), new Color(0x069764)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.SILKY), 0.25f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.FLOWERING,
                    EnumAllele.Flowering.SLOW
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(BeeDefinition.TROPICAL, MALICIOUS, 8);
        }
    },

    VIRULENT(BeeBranchDefinition.VIRULENT, "morbus", false,
            new Color(0xf013ec), new Color(0x069764)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.SILKY), 0.25f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.VENOMOUS), 0.12f)
                    .setHumidity(EnumHumidity.DAMP)
                    .setTemperature(EnumTemperature.WARM)
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.FLOWERING,
                    EnumAllele.Flowering.AVERAGE
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(MALICIOUS, INFECTIOUS, 8);
        }
    },
    
    /* VISCOUS BRANCH */
    VISCOUS(BeeBranchDefinition.VISCOUS, "liquidus", true,
            new Color(0x9470e), new Color(0x069764)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.SILKY), 0.25f)
                    .setHumidity(EnumHumidity.DAMP)
                    .setTemperature(EnumTemperature.WARM);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(BeeDefinition.EXOTIC, WATER, 10);
        }
    },

    GLUTINOUS(BeeBranchDefinition.VISCOUS, "glutina", true,
            new Color(0x1d8c27), new Color(0x069764)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.SILKY), 0.25f)
                    .setHumidity(EnumHumidity.DAMP)
                    .setTemperature(EnumTemperature.WARM);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.SPEED,
                    EnumAllele.Speed.NORMAL
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(BeeDefinition.EXOTIC, VISCOUS, 8);
        }
    },

    STICKY(BeeBranchDefinition.VISCOUS, "lentesco", true,
            new Color(0x17e328), new Color(0x069764)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.SILKY), 0.25f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.SLIME), 0.12f)
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.SPEED,
                    EnumAllele.Speed.FAST
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(VISCOUS, GLUTINOUS, 8);
        }
    },
    
    CORROSIVE(BeeBranchDefinition.CAUSTIC, "corrumpo", false,
            new Color(0x4a5c0b), new Color(0x069764)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.SILKY), 0.20f)
                    .setHumidity(EnumHumidity.DAMP)
                    .setTemperature(EnumTemperature.WARM);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(MALICIOUS, VISCOUS, 10);
        }
    },
    CAUSTIC(BeeBranchDefinition.CAUSTIC, "torrens", true,
            new Color(0x84a11d), new Color(0x069764)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.SILKY), 0.25f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.ACIDIC), 0.03f)
                    .setHumidity(EnumHumidity.DAMP)
                    .setTemperature(EnumTemperature.WARM);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(FIENDISH, CORROSIVE, 8);
        }
    },
    ACIDIC(BeeBranchDefinition.CAUSTIC, "acidus", true,
            new Color(0xc0f016), new Color(0x069764)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.SILKY), 0.20f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.ACIDIC), 0.16f)
                    .setHumidity(EnumHumidity.DAMP)
                    .setTemperature(EnumTemperature.WARM)
                    .setHasEffect();
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(CORROSIVE, CAUSTIC, 4);
        }
    },
    
    EXCITED(BeeBranchDefinition.ENERGETIC, "excita", true,
            new Color(0xff4545), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.REDSTONE), 0.10f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(VALIANT, CULTIVATED, 10);
        }
    },
    ENERGETIC(BeeBranchDefinition.ENERGETIC, "energia", false,
            new Color(0xe835c7), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.REDSTONE), 0.12f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(DILIGENT, EXCITED, 8);
        }
    },
    ECSTATIC(BeeBranchDefinition.ENERGETIC, "ecstatica", true,
            new Color(0xaf35e8), new Color(0xffdc16)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.REDSTONE), 0.20f)
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.EFFECT,
                    AlleleHelper.getAllele(BeeEffect.POWER.getUID())
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(EXCITED, ENERGETIC, 8);
        }
    },
    
    ARTIC(BeeBranchDefinition.FROZEN, "artica", true,
            new Color(0xade0e0), new Color(0xdaf5f3)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.FROZEN), 0.25f)
                    .setTemperature(EnumTemperature.ICY);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.SHORT);
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.FERTILITY, EnumAllele.Fertility.MAXIMUM);
        }

        @Override
        protected void registerMutations() {
            registerMutation(WINTRY, DILIGENT, 10);
        }
    },
    FREEZING(BeeBranchDefinition.FROZEN, "glacia", true,
            new Color(0x7be3e3), new Color(0xdaf5f3)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.FROZEN), 0.20f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.GLACIAL), 0.10f)
                    .setTemperature(EnumTemperature.ICY);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.SPEED, EnumAllele.Speed.SLOWER);
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.LIFESPAN, EnumAllele.Lifespan.SHORT);
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.FERTILITY, EnumAllele.Fertility.MAXIMUM);
        }

        @Override
        protected void registerMutations() {
            registerMutation(OCEAN, ARTIC, 10);
        }
    },
    
    SHADOW(BeeBranchDefinition.SHADOW, "shadowa", false,
            new Color(0x595959), new Color(0x333333)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.05f)
                    .setNocturnal()
                    .setTemperature(EnumTemperature.HELLISH)
                    .setHumidity(EnumHumidity.ARID)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.SHADOW), 0.05f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(SINISTER, ROCK, 10);
        }
    },
    DARKENED(BeeBranchDefinition.SHADOW, "darka", true,
            new Color(0x332e33), new Color(0x333333)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.10f)
                    .setNocturnal()
                    .setTemperature(EnumTemperature.HELLISH)
                    .setHumidity(EnumHumidity.ARID);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(SHADOW, ROCK, 8);
        }
    },
    ABYSS(BeeBranchDefinition.SHADOW, "abyssba", true,
            new Color(0x210821), new Color(0x333333)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.STONE), 0.25f)
                    .setNocturnal()
                    .setTemperature(EnumTemperature.HELLISH)
                    .setHumidity(EnumHumidity.ARID)
                    .setHasEffect();
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.EFFECT,
                    AlleleHelper.getAllele(BeeEffect.WITHER.getUID())
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(SHADOW, DARKENED, 8);
        }
    },
    
    RED(BeeBranchDefinition.PRIMARY, "rubra", true,
            new Color(0xff0000), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.RED), 0.25f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(FOREST, VALIANT, 5);
        }
    },
    YELLOW(BeeBranchDefinition.PRIMARY, "fulvus", true,
            new Color(0xffdd00), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.YELLOW), 0.25f);
        }
        
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(MEADOWS, VALIANT, 5);
        }
    },
    BLUE(BeeBranchDefinition.PRIMARY, "caeruleus", true,
            new Color(0x0022ff), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.BLUE), 0.25f);
        }
        
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(VALIANT, WATER, 5);
        }
    },
    GREEN(BeeBranchDefinition.PRIMARY, "prasinus", true,
            new Color(0x009900), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.GREEN), 0.25f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(TROPICAL, VALIANT, 5);
        }
    },
    BLACK(BeeBranchDefinition.PRIMARY, "niger", true,
            new Color(0x575757), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.BLACK), 0.25f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(VALIANT, ROCK, 5);
        }
    },
    WHITE(BeeBranchDefinition.PRIMARY, "albus", true,
            new Color(0xffffff), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.WHITE), 0.25f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(WINTRY, VALIANT, 5);
        }
    },
    
    BROWN(BeeBranchDefinition.PRIMARY, "fuscus", true,
            new Color(0x5c350f), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.BROWN), 0.25f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(MARSHY, VALIANT, 5);
        }
    },
    
    ORANGE(BeeBranchDefinition.SECONDARY, "flammeus", true,
            new Color(0xff9d00), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.ORANGE), 0.25f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(RED, YELLOW, 5);
        }
    },
    CYAN(BeeBranchDefinition.SECONDARY, "cyana", true,
            new Color(0x00ffe5), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.CYAN), 0.25f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(GREEN, BLUE, 5);
        }
    },
    PURPLE(BeeBranchDefinition.SECONDARY, "purpureus", true,
            new Color(0xae00ff), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.PURPLE), 0.25f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(RED, BLUE, 5);
        }
    },
    GRAY(BeeBranchDefinition.SECONDARY, "ravus", true,
            new Color(0xbababa), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.GRAY), 0.25f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(BLACK, WHITE, 5);
        }
    },
    LIGHTBLUE(BeeBranchDefinition.SECONDARY, "aqua", true,
            new Color(0x009dff), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.LIGHTBLUE), 0.25f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(BLUE, WHITE, 5);
        }
    },
    PINK(BeeBranchDefinition.SECONDARY, "rosaceus", true,
            new Color(0xff80df), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.PINK), 0.25f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(RED, WHITE, 5);
        }
    },
    LIMEGREEN(BeeBranchDefinition.SECONDARY, "lima", true,
            new Color(0x00ff08), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.LIMEGREEN), 0.25f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(GREEN, WHITE, 5);
        }
    },
    
    MAGENTA(BeeBranchDefinition.TERTIARY, "fuchsia", true,
            new Color(0xff00cc), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.MAGENTA), 0.25f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(PURPLE, PINK, 5);
        }
    },
    LIGHTGRAY(BeeBranchDefinition.TERTIARY, "canus", true,
            new Color(0xc9c9c9), new Color(0x8cff00)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.75f)
            		  .addSpecialty(getHoneyComb(EnumHoneyComb.LIGHTGRAY), 0.25f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(GRAY, WHITE, 5);
        }
    },
    
    CELEBRATORY(BeeBranchDefinition.FESTIVE, "celeba", true,
            new Color(0xfa0a6a), new Color(0xd40000)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies.setTemperature(EnumTemperature.ICY);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.NEVER_SLEEPS, true);
            AlleleHelper.getInstance().set(
                    template,
                    EnumBeeChromosome.EFFECT,
                    AlleleHelper.getAllele(BeeEffect.FIREWORKS.getUID())
            );
        }

        @Override
        protected void registerMutations() {
            registerMutation(AUSTERE, EXCITED, 5);
        }
    },
    
    JADED(BeeBranchDefinition.FTB, "jadeca", true,
            new Color(0xfa0a6a), new Color(0xdc8aeb)) {
        @Override
        protected void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.HONEY), 0.30f)
                    .addSpecialty(
                            ((ItemPollenCluster) ItemRegistration.POLLEN.get())
                                    .get(EnumPollenCluster.NORMAL, 1),
                            0.20f
                    )
                    .setIsNotCounted()
                    .setHasEffect()
                    .addSpecialty(getHoneyComb(EnumHoneyComb.PURPLE), 0.15f);
        }
        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(ENDED, RELIC, 2)
                    .addMutationCondition(new ConditionPerson("jadedcat"));
        }
    },
    
    QUANTUM(BeeBranchDefinition.QUANTUM, "quanta", true,
            new Color(0x37c5db), new Color(0xd50fdb)) {
        @Override
        protected void setSpeciesProperties(
                IAlleleBeeSpeciesBuilder beeSpecies
        ) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.QUARTZ), 0.25f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.CERTUS), 0.15f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.ENDERPEARL), 0.15f);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.FERTILITY,
                    EnumAllele.Fertility.NORMAL);
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.SPEED,
                    EnumAllele.Speed.SLOWEST);
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.LIFESPAN,
                    EnumAllele.Lifespan.SHORTER);
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.TEMPERATURE_TOLERANCE,
                    EnumAllele.Tolerance.NONE);
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.FLOWER_PROVIDER,
                    EnumAllele.Flowers.VANILLA);
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.NEVER_SLEEPS, false);
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.TERRITORY,
                    EnumAllele.Territory.AVERAGE);
            AlleleHelper.getInstance().set(
                    template, EnumBeeChromosome.EFFECT,
                    AlleleEffects.effectNone);
        }

        @Override
        protected void registerMutations() {
            registerMutation(SPECTRAL, SPATIAL, 5);
        }
    },

    UNUSUAL(BeeBranchDefinition.QUANTUM, "daniella", true,
            new Color(0x59a4ba), new Color(0xbaa2eb)) {
        @Override
        protected void setSpeciesProperties(
                IAlleleBeeSpeciesBuilder beeSpecies
        ) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.QUARTZ), 0.25f)
                    .setTemperature(EnumTemperature.COLD);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(SECLUDED, ENDED, 5);
        }
    },

    SPATIAL(BeeBranchDefinition.QUANTUM, "spatia", true,
            new Color(0x4c1be0), new Color(0xa44ecc)) {
        @Override
        protected void setSpeciesProperties(
                IAlleleBeeSpeciesBuilder beeSpecies
        ) {
            beeSpecies
                    .addProduct(getHoneyComb(EnumHoneyComb.QUARTZ), 0.25f)
                    .addSpecialty(getHoneyComb(EnumHoneyComb.CERTUS), 0.05f)
                    .setTemperature(EnumTemperature.COLD);
        }

        @Override
        protected void setAlleles(IAllele[] template) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(HERMITIC, UNUSUAL, 5);
        }
    };
    
    

	
    private static ItemStack getHoneyComb(EnumHoneyComb honeyComb) {
        return ((ItemHoneyComb) ItemRegistration.BEE_COMBS.get())
                .get(honeyComb, 1);
    }

    private static ItemStack getPollenCluster(EnumPollenCluster pollenCluster) {
        return ((ItemPollenCluster) ItemRegistration.POLLEN.get())
                .get(pollenCluster, 1);
    }

    private static final EnumSet<BeeDefinition> overworldHiveBees =
            EnumSet.of(FOREST, MARSHY, MEADOWS, MODEST, TROPICAL, WINTRY);

    private final BeeBranchDefinition branch;
    private final IAlleleBeeSpecies species;

    @Nullable
    private IAllele[] template;

    @Nullable
    private IBeeGenome genome;

    BeeDefinition(
            BeeBranchDefinition branch,
            String binomial,
            boolean dominant,
            Color primary,
            Color secondary
    ) {
        String lowercaseName = name().toLowerCase(Locale.ENGLISH);
        String speciesName = "species"
                + Character.toUpperCase(lowercaseName.charAt(0))
                + lowercaseName.substring(1);

        String modId = Constants.MOD_ID;
        String uid = modId + '.' + speciesName;
        String description = "for.description." + speciesName;
        String name = "for.bees.species." + lowercaseName;

        this.branch = branch;

        IAlleleBeeSpeciesBuilder speciesBuilder = BeeManager.beeFactory.createSpecies(
                modId,
                uid,
                dominant,
                "Sengir",
                name,
                description,
                branch.getBranch(),
                binomial,
                primary.getRGB(),
                secondary.getRGB()
        );

        if (isSecret()) {
            speciesBuilder.setIsSecret();
        }

        setSpeciesProperties(speciesBuilder);
        this.species = speciesBuilder.build();
    }

    protected abstract void setSpeciesProperties(IAlleleBeeSpeciesBuilder beeSpecies);

    protected abstract void setAlleles(IAllele[] template);

    protected abstract void registerMutations();

    protected boolean isSecret() {
        return false;
    }

    public static void initBees() {
        for (BeeDefinition bee : values()) {
            bee.init();
        }

        for (BeeDefinition bee : values()) {
            bee.registerMutations();
        }
    }

    public static void preInit() {
        MinecraftForge.EVENT_BUS.post(
                new AlleleSpeciesRegisterEvent<>(
                        BeeManager.beeRoot,
                        IAlleleBeeSpecies.class
                )
        );
    }

    private void init() {
        template = branch.getTemplate();

        AlleleHelper.getInstance().set(
                template,
                EnumBeeChromosome.SPECIES,
                species
        );

        setAlleles(template);

        genome = BeeManager.beeRoot.templateAsGenome(template);
        BeeManager.beeRoot.registerTemplate(template);
    }

    protected final IBeeMutationBuilder registerMutation(
            BeeDefinition parent1,
            BeeDefinition parent2,
            int chance
    ) {
        return BeeManager.beeMutationFactory.createMutation(
                parent1.species,
                parent2.species,
                getTemplate(),
                chance
        );
    }

    @Override
    public final IAllele[] getTemplate() {
        return Arrays.copyOf(template, template.length);
    }

    @Override
    public final IBeeGenome getGenome() {
        return genome;
    }

    @Override
    public final IBee getIndividual() {
        return new Bee(genome);
    }

    @Override
    public final ItemStack getMemberStack(EnumBeeType beeType) {
        IBee bee = getIndividual();
        return BeeManager.beeRoot.getMemberStack(bee, beeType);
    }

    public final IBeeDefinition getRainResist() {
        return new BeeVariation.RainResist(this);
    }
}