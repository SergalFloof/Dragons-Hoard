
package dragonshoard.forestry.arboriculture.genetics;

import javax.annotation.Nullable;
import java.awt.Color;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.authlib.GameProfile;

import net.minecraftforge.common.MinecraftForge;

import dragonshoard.forestry.api.arboriculture.EnumForestryWoodType;
import dragonshoard.forestry.api.arboriculture.EnumFruitFamily;
import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.EnumLeafType;
import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpeciesBuilder;
import dragonshoard.forestry.api.arboriculture.IFruitProvider;
import dragonshoard.forestry.api.arboriculture.IGermlingModelProvider;
import dragonshoard.forestry.api.arboriculture.ILeafProvider;
import dragonshoard.forestry.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.ITreeGenerator;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.ITreeMutationBuilder;
import dragonshoard.forestry.api.arboriculture.IWoodProvider;
import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.genetics.AlleleSpeciesRegisterEvent;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IClassification;
import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.genetics.alleles.AlleleFruits;
import dragonshoard.forestry.arboriculture.models.ModelProviderFactory;
import dragonshoard.forestry.arboriculture.tiles.TileLeaves;
import dragonshoard.forestry.arboriculture.genetics.alleles.AlleleTreeSpecies;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenAcacia;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenAcaciaVanilla;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenBalsa;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenBaobab;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenBirch;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenCherry;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenChestnut;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenCocobolo;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenDarkOak;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenDate;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenEbony;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenGiganteum;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenGreenheart;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenIpe;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenJungle;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenKapok;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenLarch;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenLemon;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenMahoe;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenMahogany;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenMaple;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenOak;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenPadauk;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenPapaya;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenPine;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenPlum;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenPoplar;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenSequoia;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenSilverLime;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenSpruce;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenTeak;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenWalnut;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenWenge;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenWillow;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenZebrawood;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.genetics.ForestryAllele;
import dragonshoard.forestry.core.genetics.alleles.AlleleBoolean;
import dragonshoard.forestry.core.genetics.alleles.AlleleHelper;
import dragonshoard.forestry.core.genetics.alleles.EnumAllele;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.core.worldgen.WorldGenBase;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.binnie.extratrees.genetics.EnumSaplingType;
import dragonshoard.binnie.extratrees.genetics.fruits.ETFruitFamily;
import dragonshoard.binnie.extratrees.wood.EnumETLog;
import dragonshoard.binnie.extratrees.gen.WorldGenApple;
import dragonshoard.binnie.extratrees.genetics.ETLeafProvider;
import dragonshoard.forestry.api.genetics.AlleleManager;

public enum TreeDefinition implements ITreeDefinition, ITreeGenerator, StringRepresentable {

    Oak(TreeBranchDefinition.QUERCUS, "appleOak", "robur", false,
            EnumLeafType.DECIDUOUS, new Color(4764952),
            new Color(4764952).brighter(), EnumVanillaWoodType.OAK) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenOak(tree);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FRUITS, AlleleFruits.fruitApple);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.AVERAGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.FASTER);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.POMES);
        }

        @Override
        protected void registerMutations() {
            // Vanilla tree.
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    DarkOak(TreeBranchDefinition.QUERCUS, "darkOak", "velutina", false,
            EnumLeafType.DECIDUOUS, new Color(4764952),
            new Color(4764952).brighter(), EnumVanillaWoodType.DARK_OAK) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenDarkOak(tree);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.AVERAGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.FASTER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.GIRTH, 2);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.POMES);
        }

        @Override
        protected void registerMutations() {
            // Vanilla tree.
        }
    },

    Birch(TreeBranchDefinition.BETULA, "silverBirch", "pendula", false,
            EnumLeafType.DECIDUOUS, new Color(8431445),
            new Color(0xb0c648), EnumVanillaWoodType.BIRCH) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenBirch(tree);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.AVERAGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.FASTER);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
        }

        @Override
        protected void registerMutations() {
            // Vanilla tree.
        }
    },

    SilverLime(TreeBranchDefinition.TILIA, "silverLime", "pendula", true,
            EnumLeafType.DECIDUOUS, new Color(0x5ea107),
            new Color(0x5ea107).brighter(), EnumForestryWoodType.LIME) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenSilverLime(tree);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.YIELD, EnumAllele.Yield.LOWER);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.NUX)
                    .addFruitFamily(EnumFruitFamily.PRUNES)
                    .addFruitFamily(EnumFruitFamily.POMES)
                    .setRarity(0.005F);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Birch, Oak, 15);
        }
    },

    Walnut(TreeBranchDefinition.JUGLANS, "commonWalnut", "regia", true,
            EnumLeafType.DECIDUOUS, new Color(0x798c55),
            new Color(0xb0c648), EnumForestryWoodType.WALNUT) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenWalnut(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.NUX)
                    .addFruitFamily(EnumFruitFamily.PRUNES)
                    .addFruitFamily(EnumFruitFamily.POMES);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FRUITS, AlleleFruits.fruitWalnut);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.LOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.YIELD, EnumAllele.Yield.AVERAGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.AVERAGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.GIRTH, 2);
        }

        @Override
        protected void registerMutations() {
            registerMutation(SilverLime, Cherry, 10);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Chestnut(TreeBranchDefinition.CASTANEA, "sweetChestnut", "sativa", true,
            EnumLeafType.DECIDUOUS, new Color(0x5ea107),
            new Color(0xb0c648), EnumForestryWoodType.CHESTNUT) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenChestnut(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.NUX)
                    .addFruitFamily(EnumFruitFamily.PRUNES)
                    .addFruitFamily(EnumFruitFamily.POMES);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FRUITS, AlleleFruits.fruitChestnut);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.YIELD, EnumAllele.Yield.AVERAGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.LARGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.GIRTH, 2);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Walnut, SilverLime, 10);
            registerMutation(Walnut, Cherry, 10);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Cherry(TreeBranchDefinition.PRUNUS, "hillCherry", "serrulata", true,
            EnumLeafType.DECIDUOUS, new Color(0xe691da),
            new Color(0xe63e59), EnumForestryWoodType.CHERRY) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenCherry(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.PRUNES)
                    .addFruitFamily(EnumFruitFamily.POMES)
                    .setRarity(0.0015F);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FRUITS, AlleleFruits.fruitCherry);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.YIELD, EnumAllele.Yield.AVERAGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.SMALLER);
        }

        @Override
        protected void registerMutations() {
            registerMutation(SilverLime, Oak, 10);
            registerMutation(SilverLime, Birch, 10);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Lemon(TreeBranchDefinition.CITRUS, "lemon", "limon", true,
            EnumLeafType.DECIDUOUS, new Color(0x88af54),
            new Color(0xa3b850), EnumForestryWoodType.CITRUS) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLemon(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.PRUNES)
                    .addFruitFamily(EnumFruitFamily.POMES);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FRUITS, AlleleFruits.fruitLemon);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.YIELD, EnumAllele.Yield.LOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.AVERAGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.SMALLEST);
        }

        @Override
        protected void registerMutations() {
            registerMutation(SilverLime, Cherry, 5);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Plum(TreeBranchDefinition.PRUNUS, "plum", "domestica", true,
            EnumLeafType.DECIDUOUS, new Color(0x589246),
            new Color(0xa3b850), EnumForestryWoodType.PLUM) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPlum(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.PRUNES)
                    .addFruitFamily(EnumFruitFamily.POMES)
                    .setRarity(0.005F)
                    .setTemperature(EnumTemperature.WARM)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FRUITS, AlleleFruits.fruitPlum);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.YIELD, EnumAllele.Yield.HIGH);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.AVERAGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.SMALLEST);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Lemon, Cherry, 5);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Maple(TreeBranchDefinition.ACER, "sugarMaple", "saccharum", true,
            EnumLeafType.MAPLE, new Color(0xd4f425),
            new Color(0x619a3c), EnumForestryWoodType.MAPLE) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenMaple(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.PRUNES)
                    .addFruitFamily(EnumFruitFamily.POMES)
                    .setRarity(0.0025F);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.AVERAGE);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Spruce, Larch, 5);
        }
    },

    Spruce(TreeBranchDefinition.PICEA, "redSpruce", "abies", false,
            EnumLeafType.CONIFERS, new Color(6396257),
            new Color(0x539d12), EnumVanillaWoodType.SPRUCE) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenSpruce(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.AVERAGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.AVERAGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.FASTER);
        }

        @Override
        protected void registerMutations() {
            // Vanilla tree.
        }
    },

    Larch(TreeBranchDefinition.LARIX, "mundaneLarch", "decidua", true,
            EnumLeafType.CONIFERS, new Color(0x698f90),
            new Color(0x569896), EnumForestryWoodType.LARCH) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLarch(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.setRarity(0.0025F).setTemperature(EnumTemperature.COLD);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.AVERAGE);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Spruce, Birch, 10);
            registerMutation(Spruce, Oak, 10);
        }
    },

    Pine(TreeBranchDefinition.PINUS, "bullPine", "sabiniana", true,
            EnumLeafType.CONIFERS, new Color(0xfeff8f),
            new Color(0xffd98f), EnumForestryWoodType.PINE) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPine(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.setRarity(0.0025F).setTemperature(EnumTemperature.COLD);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.AVERAGE);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Spruce, Larch, 10);
        }
    },

    Sequoia(TreeBranchDefinition.SEQUOIA, "coastSequoia", "sempervirens", false,
            EnumLeafType.CONIFERS, new Color(0x418e71),
            new Color(0x569896), EnumForestryWoodType.SEQUOIA) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenSequoia(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.LARGEST);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.SLOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.GIRTH, 3);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FIREPROOF, EnumAllele.Fireproof.TRUE);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Larch, Pine, 5);
        }
    },

    Gigant(TreeBranchDefinition.SEQUOIADENDRON, "giantSequoia", "giganteum", false,
            EnumLeafType.CONIFERS, new Color(0x738434),
            new Color(0x738434).brighter(), EnumForestryWoodType.GIGANTEUM) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenGiganteum(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.setComplexity(10);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.GIGANTIC);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWEST);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.SLOWEST);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.GIRTH, 4);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FIREPROOF, EnumAllele.Fireproof.TRUE);
        }

        @Override
        protected void registerMutations() {
            // Available through rare villager trades.
        }
    },

    Jungle(TreeBranchDefinition.TROPICAL, "jungle", "tectona", false,
            EnumLeafType.JUNGLE, new Color(4764952),
            new Color(0x658917), EnumVanillaWoodType.JUNGLE) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenJungle(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FRUITS, AlleleFruits.fruitCocoa);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.LARGER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.FAST);
        }

        @Override
        protected void registerMutations() {
            // Vanilla tree.
        }
    },

    Teak(TreeBranchDefinition.TECTONA, "teak", "grandis", true,
            EnumLeafType.JUNGLE, new Color(0xfeff8f),
            new Color(0xffd98f), EnumForestryWoodType.TEAK) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTeak(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .setRarity(0.0025F)
                    .setTemperature(EnumTemperature.WARM)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWER);
        }

        @Override
        protected void registerMutations() {
            registerMutation(DarkOak, Jungle, 10);
        }
    },

    Ipe(TreeBranchDefinition.TABEBUIA, "ipe", "serratifolia", true,
            EnumLeafType.JUNGLE, new Color(0xfdd207),
            new Color(0xad8f04), EnumForestryWoodType.IPE) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenIpe(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.LARGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.GIRTH, 2);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Teak, DarkOak, 10);
        }
    },

    Kapok(TreeBranchDefinition.CEIBA, "kapok", "pentandra", true,
            EnumLeafType.JUNGLE, new Color(0x89987b),
            new Color(0x89aa9e), EnumForestryWoodType.KAPOK) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenKapok(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .addFruitFamily(EnumFruitFamily.PRUNES);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.LARGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.SLOW);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Jungle, Teak, 10);
        }
    },

    Ebony(TreeBranchDefinition.EBONY, "myrtleEbony", "pentamera", true,
            EnumLeafType.JUNGLE, new Color(0xa2d24a),
            new Color(0xc4d24a), EnumForestryWoodType.EBONY) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenEbony(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .addFruitFamily(EnumFruitFamily.PRUNES)
                    .setRarity(0.0005F)
                    .setTemperature(EnumTemperature.WARM)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.AVERAGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.SLOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.GIRTH, 3);
        }

        @Override
        protected void registerMutations() {
            registerMutation(DarkOak, Kapok, 10);
        }
    },

    Zebrawood(TreeBranchDefinition.ASTRONIUM, "zebrawood", "graveolens", false,
            EnumLeafType.JUNGLE, new Color(0xa2d24a),
            new Color(0xc4d24a), EnumForestryWoodType.ZEBRAWOOD) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenZebrawood(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.NUX)
                    .setRarity(0.0005F)
                    .setTemperature(EnumTemperature.WARM)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.LARGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.GIRTH, 2);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Ebony, Poplar, 5);
        }
    },

    Mahogony(TreeBranchDefinition.MAHOGANY, "yellowMeranti", "gibbosa", true,
            EnumLeafType.JUNGLE, new Color(0x8ab154),
            new Color(0xa9b154), EnumForestryWoodType.MAHOGANY) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenMahogany(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .setRarity(0.0005F)
                    .setTemperature(EnumTemperature.WARM)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.LARGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.SLOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.GIRTH, 2);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Kapok, Ebony, 10);
        }
    },

    AcaciaVanilla(TreeBranchDefinition.ACACIA, "acacia", "aneura", true,
            EnumLeafType.DECIDUOUS, new Color(0x616101),
            new Color(0xb3b302), EnumVanillaWoodType.ACACIA) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenAcaciaVanilla(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .addFruitFamily(EnumFruitFamily.NUX);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
        }

        @Override
        protected void registerMutations() {
            // Vanilla tree.
        }
    },

    Acacia(TreeBranchDefinition.ACACIA, "desertAcacia", "erioloba", true,
            EnumLeafType.DECIDUOUS, new Color(0x748C1C),
            new Color(0xb3b302), EnumForestryWoodType.ACACIA) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenAcacia(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .addFruitFamily(EnumFruitFamily.NUX)
                    .setRarity(0.005F)
                    .setTemperature(EnumTemperature.WARM)
                    .setHumidity(EnumHumidity.ARID);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
        }

        @Override
        protected void registerMutations() {
            registerMutation(Teak, Balsa, 10);
        }
    },

    Padauk(TreeBranchDefinition.PTEROCARPUS, "padauk", "soyauxii", true,
            EnumLeafType.DECIDUOUS, new Color(0xd0df8c),
            new Color(0x435c32), EnumForestryWoodType.PADAUK) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPadauk(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .setRarity(0.005F)
                    .setTemperature(EnumTemperature.WARM);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.LARGE);
        }

        @Override
        protected void registerMutations() {
            registerMutation(AcaciaVanilla, Jungle, 10);
        }
    },

    Balsa(TreeBranchDefinition.OCHROMA, "balsa", "pyramidale", true,
            EnumLeafType.DECIDUOUS, new Color(0x59ac00),
            new Color(0xfeff8f), EnumForestryWoodType.BALSA) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenBalsa(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .addFruitFamily(EnumFruitFamily.NUX)
                    .setRarity(0.0005F)
                    .setHumidity(EnumHumidity.DAMP)
                    .setTemperature(EnumTemperature.WARM);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.HIGH);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.LARGE);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Teak, AcaciaVanilla, 10);
        }
    },

    Cocobolo(TreeBranchDefinition.DALBERGIA, "cocobolo", "retusa", false,
            EnumLeafType.DECIDUOUS, new Color(0x6aa17a),
            new Color(0x487d4c), EnumForestryWoodType.COCOBOLO) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenCocobolo(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .setRarity(0.0005F)
                    .setTemperature(EnumTemperature.WARM);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.LARGEST);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Acacia, DarkOak, 10);
        }
    },

    Wenge(TreeBranchDefinition.MILLETTIA, "wenge", "laurentii", true,
            EnumLeafType.DECIDUOUS, new Color(0xada157),
            new Color(0xad8a57), EnumForestryWoodType.WENGE) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenWenge(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .addFruitFamily(EnumFruitFamily.NUX)
                    .setRarity(0.0005F)
                    .setHumidity(EnumHumidity.DAMP)
                    .setTemperature(EnumTemperature.WARM);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.LOWEST);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.GIRTH, 2);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Cocobolo, Balsa, 10);
        }
    },

    Baobab(TreeBranchDefinition.ADANSONIA, "grandidierBaobab", "digitata", true,
            EnumLeafType.DECIDUOUS, new Color(0xfeff8f),
            new Color(0xffd98f), EnumForestryWoodType.BAOBAB) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenBaobab(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .addFruitFamily(EnumFruitFamily.NUX)
                    .setRarity(0.005F)
                    .setTemperature(EnumTemperature.HOT)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.LARGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.SLOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.GIRTH, 3);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Balsa, Wenge, 10);
        }
    },

    Mahoe(TreeBranchDefinition.TALIPARITI, "blueMahoe", "elatum", true,
            EnumLeafType.DECIDUOUS, new Color(0xa0ba1b),
            new Color(0x79a175), EnumForestryWoodType.MAHOE) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenMahoe(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .addFruitFamily(EnumFruitFamily.POMES)
                    .addFruitFamily(EnumFruitFamily.PRUNES)
                    .setRarity(0.000005F)
                    .setTemperature(EnumTemperature.WARM);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.SMALL);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.HIGH);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.SLOWEST);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Balsa, Acacia, 5);
        }
    },

    Willow(TreeBranchDefinition.SALIX, "whiteWillow", "alba", true,
            EnumLeafType.WILLOW, new Color(0xa3b8a5),
            new Color(0xa3b850), EnumForestryWoodType.WILLOW) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenWillow(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.NUX)
                    .addFruitFamily(EnumFruitFamily.PRUNES)
                    .addFruitFamily(EnumFruitFamily.POMES)
                    .setRarity(0.0025F)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.AVERAGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.FASTER);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Oak, Birch, 10)
                    .restrictTemperature(EnumTemperature.WARM, EnumTemperature.HOT)
                    .restrictHumidity(EnumHumidity.DAMP);

            registerMutation(Oak, SilverLime, 10)
                    .restrictTemperature(EnumTemperature.WARM, EnumTemperature.HOT)
                    .restrictHumidity(EnumHumidity.DAMP);

            registerMutation(SilverLime, Birch, 10)
                    .restrictTemperature(EnumTemperature.WARM, EnumTemperature.HOT)
                    .restrictHumidity(EnumHumidity.DAMP);
        }
    },

    Sipiri(TreeBranchDefinition.CHLOROCARDIUM, "sipiri", "rodiei", true,
            EnumLeafType.DECIDUOUS, new Color(0x678911),
            new Color(0x79a175), EnumForestryWoodType.GREENHEART) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenGreenheart(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .setRarity(0.0025F)
                    .setTemperature(EnumTemperature.WARM)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.LARGE);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.SLOW);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Kapok, Mahogony, 10)
                    .restrictTemperature(EnumTemperature.WARM, EnumTemperature.HOT)
                    .restrictHumidity(EnumHumidity.DAMP);
        }
    },

    Papaya(TreeBranchDefinition.CARICA, "papaya", "papaya", true,
            EnumLeafType.PALM, new Color(0x6d9f58),
            new Color(0x75E675), EnumForestryWoodType.PAPAYA) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPapaya(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .addFruitFamily(EnumFruitFamily.NUX)
                    .setRarity(0.005F)
                    .setTemperature(EnumTemperature.WARM)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FRUITS, AlleleFruits.fruitPapaya);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWER);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.AVERAGE);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Jungle, Cherry, 5);
        }
    },

    Date(TreeBranchDefinition.PHOENIX, "datePalm", "dactylifera", true,
            EnumLeafType.PALM, new Color(0xcbcd79),
            new Color(0xB3F370), EnumForestryWoodType.PALM) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenDate(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.JUNGLE)
                    .addFruitFamily(EnumFruitFamily.NUX)
                    .setRarity(0.005F)
                    .setTemperature(EnumTemperature.WARM)
                    .setHumidity(EnumHumidity.DAMP);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FRUITS, AlleleFruits.fruitDates);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.YIELD, EnumAllele.Yield.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.AVERAGE);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Jungle, Papaya, 5);
        }
    },

    Poplar(TreeBranchDefinition.POPULUS, "whitePoplar", "alba", true,
            EnumLeafType.DECIDUOUS, new Color(0xa3b8a5),
            new Color(0x539d12), EnumForestryWoodType.POPLAR) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPoplar(tree);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder treeSpecies) {
            treeSpecies.addFruitFamily(EnumFruitFamily.PRUNES)
                    .addFruitFamily(EnumFruitFamily.POMES);
        }

        @Override
        protected void setAlleles(IAllele[] alleles) {
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.HEIGHT, EnumAllele.Height.SMALL);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOW);
            AlleleHelper.getInstance().set(alleles, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.SLOWER);
        }

        @Override
        protected void registerMutations() {
            registerMutation(Birch, Willow, 5);
            registerMutation(Oak, Willow, 5);
            registerMutation(SilverLime, Willow, 5);
        }
    },
    OrchardApple(
            "malus",
            "domestica",
            EnumLeafType.DECIDUOUS,
            new Color(0x09E67E),
            new Color(0xFF9CF3),
            EnumSaplingType.Default,
            EnumETLog.Apple,
            new Color(0x7B7A7B)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenApple.OrchardApple(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(
                    EnumTreeChromosome.FRUITS,
                    AlleleFruits.fruitApple
            );
            template.set(
                    EnumTreeChromosome.YIELD,
                    ForestryAllele.Yield.Higher.getAllele()
            );
        }

        @Override
        protected void setSpeciesProperties(
                IAlleleTreeSpeciesBuilder species
        ) {
            species.addFruitFamily(
                    AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes")
            );
            species.addFruitFamily(
                    AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes")
            );
            species.addFruitFamily(ETFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    };

	public static final TreeDefinition[] VALUES = values();

	private final TreeBranchDefinition branch;
	private IClassification classification;
	private IAlleleTreeSpecies species;
	private final IWoodType woodType;
	private final ExtraTreeData extraTreeData;

	private IAllele[] template;
	private ITreeGenome genome;

    TreeDefinition(
            TreeBranchDefinition branch,
            String speciesName,
            String binomial,
            boolean dominant,
            EnumLeafType leafType,
            Color primary,
            Color secondary,
            IWoodType woodType) {

        String uid = Constants.MOD_ID + ".tree" + this;
        String unlocalizedDescription = "for.description.tree" + this;
        String unlocalizedName = "for.trees.species." + speciesName;

        this.branch = branch;
        this.classification = branch.getBranch();
        this.extraTreeData = null;

        ILeafSpriteProvider leafIconProvider =
                TreeManager.treeFactory.getLeafIconProvider(
                        leafType,
                        primary,
                        secondary
                );

        IGermlingModelProvider germlingIconProvider =
                ModelProviderFactory.create(
                        woodType,
                        uid,
                        leafIconProvider
                );

        IWoodProvider woodProvider = WoodProviderFactory.create(woodType);
        ILeafProvider leafProvider = new LeafProvider();

        IAlleleTreeSpeciesBuilder speciesBuilder =
                TreeManager.treeFactory.createSpecies(
                        uid,
                        unlocalizedName,
                        "Sengir",
                        unlocalizedDescription,
                        dominant,
                        classification,
                        binomial,
                        Constants.MOD_ID,
                        leafIconProvider,
                        germlingIconProvider,
                        woodProvider,
                        this,
                        leafProvider
                );

        setSpeciesProperties(speciesBuilder);

        this.species = speciesBuilder.build();
        this.woodType = woodType;
    }

    TreeDefinition(
            String branchName,
            String binomial,
            EnumLeafType leafType,
            Color leafColor,
            Color leafPollinatedColor,
            EnumSaplingType saplingType,
            IWoodType woodType,
            Color woodColor
    ) {
        this.branch = null;
        this.classification = null;
        this.species = null;
        this.woodType = woodType;

        this.extraTreeData = new ExtraTreeData(
                branchName,
                binomial,
                leafType,
                leafColor,
                leafPollinatedColor,
                saplingType,
                woodColor
        );
    }
    
    protected void setSpeciesProperties(
            IAlleleTreeSpeciesBuilder treeSpecies
    ) {
    }

    protected void setAlleles(IAllele[] alleles) {
    }

    protected void setExtraTreeAlleles(AlleleTemplate template) {
    }

    protected void registerMutations() {
    }

    public boolean hasFruitLeaves() {
        return false;
    }

    @Override
    public boolean setLogBlock(
            ITreeGenome genome,
            Level level,
            BlockPos pos,
            Direction direction) {

        AlleleBoolean fireproofAllele =
                (AlleleBoolean) genome.getActiveAllele(
                        EnumTreeChromosome.FIREPROOF
                );

        boolean fireproof = fireproofAllele.getValue();

        BlockState logBlock = TreeManager.woodAccess.getBlock(
                woodType,
                WoodBlockKind.LOG,
                fireproof
        );

        return level.setBlock(
                pos,
                logBlock.setValue(
                        RotatedPillarBlock.AXIS,
                        direction.getAxis()
                ),
                3
        );
    }


    @Override
    @Deprecated
    public boolean setLeaves(
            ITreeGenome genome,
            Level level,
            @Nullable GameProfile owner,
            BlockPos pos) {

        return setLeavesInternal(
                genome,
                level,
                owner,
                pos,
                level.getRandom()::nextFloat
        );
    }

    @Override
    public boolean setLeaves(
            ITreeGenome genome,
            Level level,
            @Nullable GameProfile owner,
            BlockPos pos,
            Random random) {

        return setLeavesInternal(
                genome,
                level,
                owner,
                pos,
                random::nextFloat
        );
    }

    private boolean setLeavesInternal(
            ITreeGenome genome,
            Level level,
            @Nullable GameProfile owner,
            BlockPos pos,
            java.util.function.DoubleSupplier randomFloat) {

        if (owner == null && genome.matchesTemplateGenome()) {
            IFruitProvider fruitProvider = genome.getFruitProvider();
            String speciesUid = genome.getPrimary().getUID();

            BlockState defaultLeaves;

            if (fruitProvider.isFruitLeaf(genome, level, pos)
                    && randomFloat.getAsDouble()
                    <= fruitProvider.getFruitChance(genome, level, pos)) {

                defaultLeaves =
                        BlockRegistration.getDefaultLeavesFruit(speciesUid);
            } else {
                defaultLeaves =
                        BlockRegistration.getDefaultLeaves(speciesUid);
            }

            return defaultLeaves != null
                    && level.setBlock(pos, defaultLeaves, 3);
        }

        BlockState leaves =
                BlockRegistration.LEAVES.get().defaultBlockState();

        boolean placed = level.setBlock(pos, leaves, 3);

        if (!placed) {
            return false;
        }

        TileLeaves tileLeaves =
                TileUtil.getTile(level, pos, TileLeaves.class);

        if (tileLeaves == null) {
            level.removeBlock(pos, false);
            return false;
        }

        if (owner != null) {
            tileLeaves.getOwnerHandler().setOwner(owner);
        }

        tileLeaves.setTree(new Tree(genome));

        level.sendBlockUpdated(pos, leaves, leaves, 3);

        return true;
    }

    public static void initTrees() {
        initTrees(false);
    }

    public static void initExtraTrees() {
        initTrees(true);
        addCitrusToPruneTrees();
    }

    private static void initTrees(boolean extraTrees) {
        for (TreeDefinition tree : VALUES) {
            if ((tree.extraTreeData != null) == extraTrees) {
                tree.init();
            }
        }

        for (TreeDefinition tree : VALUES) {
            if ((tree.extraTreeData != null) == extraTrees) {
                tree.registerMutations();
            }
        }
    }

    private void init() {
    	if (branch != null) {
    	    template = branch.getTemplate();
    	} else {
    	    template = TreeManager.treeRoot.getDefaultTemplate();
    	    template[EnumTreeChromosome.FRUITS.ordinal()] =
    	            AlleleManager.alleleRegistry.getAllele("forestry.fruitNone");
    	}

        AlleleHelper.getInstance().set(
                template,
                EnumTreeChromosome.SPECIES,
                species
        );

        setAlleles(template);
        
        if (branch == null) {
            setExtraTreeAlleles(new AlleleTemplate(template));
        }

        genome = TreeManager.treeRoot.templateAsGenome(template);

        TreeManager.treeRoot.registerTemplate(template);
    }

    protected final ITreeMutationBuilder registerMutation(
            TreeDefinition parent1,
            TreeDefinition parent2,
            int chance) {

        return TreeManager.treeMutationFactory.createMutation(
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

    public final String getUID() {
        return species.getUID();
    }

    public final String getUnlocalizedName() {
        return species.getUnlocalizedName();
    }

    @Override
    public final ITreeGenome getGenome() {
        return genome;
    }
    
    public final IAlleleTreeSpecies getSpecies() {
        return species;
    }

    @Override
    public final ITree getIndividual() {
        return new Tree(genome);
    }

    @Override
    public final ItemStack getMemberStack(EnumGermlingType treeType) {
        ITree tree = getIndividual();
        return TreeManager.treeRoot.getMemberStack(tree, treeType);
    }

    public static void preInit() {
        MinecraftForge.EVENT_BUS.post(
                new AlleleSpeciesRegisterEvent(
                        TreeManager.treeRoot,
                        IAlleleTreeSpecies.class
                )
        );

        preInitExtraTrees();
    }
    
    public static void preInitExtraTrees() {
        for (TreeDefinition tree : VALUES) {
            if (tree.extraTreeData != null && tree.species == null) {
                tree.preInitExtraTree();
            }
        }
    }

    private void preInitExtraTree() {
        ExtraTreeData data = extraTreeData;

        String scientificName = data.branchName().substring(0, 1)
                .toUpperCase(Locale.ENGLISH)
                + data.branchName().substring(1);

        String classificationUid = "trees." + data.branchName();

        classification = AlleleManager.alleleRegistry.getClassification(
                "genus." + classificationUid
        );

        if (classification == null) {
            classification = AlleleManager.alleleRegistry
                    .createAndRegisterClassification(
                            IClassification.EnumClassLevel.GENUS,
                            classificationUid,
                            scientificName
                    );
        }

        String uid = name().toLowerCase(Locale.ENGLISH);

        ILeafSpriteProvider leafSpriteProvider =
                TreeManager.treeFactory.getLeafIconProvider(
                        data.leafType(),
                        data.leafColor(),
                        data.leafPollinatedColor()
                );

        IGermlingModelProvider germlingModelProvider =
                data.saplingType().getGermlingModelProvider(
                        data.leafColor(),
                        data.woodColor()
                );

        IWoodProvider woodProvider = WoodProviderFactory.create(woodType);

        IAlleleTreeSpeciesBuilder speciesBuilder =
                TreeManager.treeFactory.createSpecies(
                        uid,
                        String.format("extratrees.species.%s.name", uid),
                        "Binnie",
                        String.format("extratrees.species.%s.desc", uid),
                        true,
                        classification,
                        data.binomial(),
                        Constants.EXTRA_TREES_MOD_ID,
                        leafSpriteProvider,
                        germlingModelProvider,
                        woodProvider,
                        this,
                        new ETLeafProvider()
                );

        setSpeciesProperties(speciesBuilder);
        species = speciesBuilder.build();
        classification.addMemberSpecies(species);
    }

    public String getName() {
        return name().toLowerCase(Locale.ENGLISH);
    }

    @Override
    public String getSerializedName() {
        return getName();
    }

    public int getMetadata() {
        return ordinal();
    }
    
    private static void addCitrusToPruneTrees() {
        for (IAllele allele : AlleleManager.alleleRegistry
                .getRegisteredAlleles(EnumTreeChromosome.SPECIES)) {

            if (allele instanceof AlleleTreeSpecies tree
                    && tree.getSuitableFruit().contains(EnumFruitFamily.PRUNES)) {
                tree.addFruitFamily(ETFruitFamily.CITRUS);
            }
        }
    }

    public static TreeDefinition byMetadata(int meta) {
        if (meta < 0 || meta >= VALUES.length) {
            meta = 0;
        }

        return VALUES[meta];
    }
    
    private record ExtraTreeData(
            String branchName,
            String binomial,
            EnumLeafType leafType,
            Color leafColor,
            Color leafPollinatedColor,
            EnumSaplingType saplingType,
            Color woodColor
    ) {}
    
    protected static class AlleleTemplate {
        private final IAllele[] alleles;

        protected AlleleTemplate(IAllele[] alleles) {
            this.alleles = alleles;
        }

        public void set(EnumTreeChromosome chromosome, IAllele allele) {
            AlleleHelper.getInstance().set(alleles, chromosome, allele);
        }

        public IAllele[] getAlleles() {
            return alleles;
        }
    }
}
