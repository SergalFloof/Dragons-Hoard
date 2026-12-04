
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
import dragonshoard.forestry.api.genetics.EnumTolerance;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IClassification;
import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.genetics.alleles.AlleleFruits;
import dragonshoard.forestry.arboriculture.models.ModelProviderFactory;
import dragonshoard.forestry.arboriculture.tiles.TileLeaves;
import dragonshoard.forestry.arboriculture.genetics.alleles.AlleleTreeSpecies;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenAcacia;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenAcaciaVanilla;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenAlder;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenApple;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenAsh;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenBalsa;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenBanana;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenBaobab;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenBeech;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenBirch;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenCherry;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenChestnut;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenCocobolo;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenConifer;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenDarkOak;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenDate;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenEbony;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenEucalyptus;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenExtraTree;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenFir;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenGiganteum;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenGreenheart;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenHolly;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenIpe;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenJungle;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenKapok;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenLarch;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenLazy;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenLemon;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenMahoe;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenMahogany;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenMaple;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenOak;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenPadauk;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenPalm;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenPapaya;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenPine;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenPlum;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenPoplar;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenSequoia;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenShrub;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenSilverLime;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenSorbus;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenSpruce;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenTeak;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenTree2;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenTree3;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenTropical;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenWalnut;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenWenge;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenWillow;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenZebrawood;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.genetics.ForestryAllele;
import dragonshoard.forestry.core.genetics.alleles.AlleleBoolean;
import dragonshoard.forestry.core.genetics.alleles.AlleleHelper;
import dragonshoard.forestry.core.genetics.alleles.EnumAllele;
import dragonshoard.forestry.core.genetics.mutations.MutationConditionMinimumHeight;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.core.worldgen.WorldGenBase;
import dragonshoard.forestry.registration.BlockRegistration;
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
            EnumForestryWoodType.APPLE,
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
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    SweetCrabapple(
            "malus",
            "coronaria",
            EnumLeafType.DECIDUOUS,
            new Color(0x7A9953),
            new Color(0xFC359F),
            EnumSaplingType.Default,
            EnumForestryWoodType.APPLE,
            new Color(0x7B7A7B)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenApple.SweetCrabapple(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(
                    EnumTreeChromosome.FRUITS,
                    AlleleFruits.fruitCrabapple
            );
            template.set(
                    EnumTreeChromosome.YIELD,
                    ForestryAllele.Yield.High.getAllele()
            );
            template.set(
                    EnumTreeChromosome.SAPPINESS,
                    ForestryAllele.Sappiness.Average.getAllele()
            );
            template.set(
                    EnumTreeChromosome.MATURATION,
                    ForestryAllele.Maturation.Fast.getAllele()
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
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    FloweringCrabapple(
            "malus",
            "hopa",
            EnumLeafType.DECIDUOUS,
            new Color(0x7A9953),
            new Color(0xFC359F),
            EnumSaplingType.Default,
            EnumForestryWoodType.APPLE,
            new Color(0x7B7A7B)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenApple.FloweringCrabapple(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(
                    EnumTreeChromosome.FRUITS,
                    AlleleFruits.fruitCrabapple
            );
            template.set(
                    EnumTreeChromosome.FERTILITY,
                    ForestryAllele.Saplings.Average.getAllele()
            );
            template.set(
                    EnumTreeChromosome.YIELD,
                    ForestryAllele.Yield.Average.getAllele()
            );
            template.set(
                    EnumTreeChromosome.SAPPINESS,
                    ForestryAllele.Sappiness.Low.getAllele()
            );
            template.set(
                    EnumTreeChromosome.MATURATION,
                    ForestryAllele.Maturation.Fast.getAllele()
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
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    PrairieCrabapple(
            "malus",
            "ioensis",
            EnumLeafType.DECIDUOUS,
            new Color(0x7A9953),
            new Color(0xFC359F),
            EnumSaplingType.Default,
            EnumForestryWoodType.APPLE,
            new Color(0x7B7A7B)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenApple.PrairieCrabapple(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(
                    EnumTreeChromosome.FRUITS,
                    AlleleFruits.fruitCrabapple
            );
            template.set(
                    EnumTreeChromosome.HEIGHT,
                    ForestryAllele.TreeHeight.Smallest.getAllele()
            );
            template.set(
                    EnumTreeChromosome.FERTILITY,
                    ForestryAllele.Saplings.Low.getAllele()
            );
            template.set(
                    EnumTreeChromosome.YIELD,
                    ForestryAllele.Yield.Average.getAllele()
            );
            template.set(
                    EnumTreeChromosome.SAPPINESS,
                    ForestryAllele.Sappiness.Average.getAllele()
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
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Blackthorn(
            "prunus",
            "spinosa",
            EnumLeafType.DECIDUOUS,
            new Color(0x6D8F1E),
            new Color(0xFF87C7),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.PLUM,
            new Color(0xB68661)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPlum(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitBlackthorn);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Low.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Average.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    CherryPlum(
            "prunus", "cerasifera",
            EnumLeafType.DECIDUOUS,
            new Color(0x6D8F1E),
            new Color(0xFF87C7),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.PLUM,
            new Color(0xB68661)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPlum(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitCherryPlum);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Lower.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Average.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Peach(
            "prunus", "persica",
            EnumLeafType.DECIDUOUS,
            new Color(0x6D8F1E),
            new Color(0xFF269A),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.PLUM,
            new Color(0xB68661)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPlum(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitPeach);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Average.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Nectarine(
            "prunus", "nectarina",
            EnumLeafType.DECIDUOUS,
            new Color(0x6D8F1E),
            new Color(0xFF269A),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.PLUM,
            new Color(0xB68661)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPlum(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitNectarine);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Average.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Apricot(
            "prunus", "armeniaca",
            EnumLeafType.DECIDUOUS,
            new Color(0x6D8F1E),
            new Color(0xF5B8D8),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.PLUM,
            new Color(0xB68661)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPlum(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitApricot);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Low.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Average.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Almond(
            "prunus", "amygdalus",
            EnumLeafType.DECIDUOUS,
            new Color(0x6D8F1E),
            new Color(0xF584C0),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.PLUM,
            new Color(0xB68661)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPlum(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitAlmond);
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Lower.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    WildCherry(
            "prunus", "avium",
            EnumLeafType.DECIDUOUS,
            new Color(0x6D8F1E),
            new Color(0xF7EBF6),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CHERRY,
            new Color(0x716850)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPlum(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitWildCherry);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Lower.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
            species.setTemperature(EnumTemperature.NORMAL);
            species.setRarity(0.0015F);
            species.setGrowthProvider(new ClimateGrowthProvider(
                    EnumTemperature.NORMAL,
                    EnumTolerance.BOTH_1,
                    EnumHumidity.NORMAL,
                    EnumTolerance.NONE
            ));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    SourCherry(
            "prunus", "cerasus",
            EnumLeafType.DECIDUOUS,
            new Color(0x6D8F1E),
            new Color(0xF7EBF6),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CHERRY,
            new Color(0x716850)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPlum(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitSourCherry);
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Lower.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    BlackCherry(
            "prunus", "serotina",
            EnumLeafType.DECIDUOUS,
            new Color(0x6D8F1E),
            new Color(0xFAE1F8),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CHERRY,
            new Color(0x716850)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPlum(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitBlackCherry);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Lowest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },
    

    Orange(
            "citrus", "sinensis",
            EnumLeafType.JUNGLE,
            new Color(0x88AF54), new Color(0xA3B850),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CITRUS,
            new Color(0x5B4B39)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLemon(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitOrange);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Average.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Manderin(
            "citrus", "reticulata",
            EnumLeafType.JUNGLE,
            new Color(0x88AF54), new Color(0xA3B850),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CITRUS,
            new Color(0x5B4B39)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLemon(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitManderin);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.High.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Satsuma(
            "citrus", "unshiu",
            EnumLeafType.JUNGLE,
            new Color(0x88AF54), new Color(0xA3B850),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CITRUS,
            new Color(0x5B4B39)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLemon(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitSatsuma);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Low.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Tangerine(
            "citrus", "tangerina",
            EnumLeafType.JUNGLE,
            new Color(0x88AF54), new Color(0xA3B850),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CITRUS,
            new Color(0x5B4B39)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLemon(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitTangerine);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Average.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Faster.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Lime(
            "citrus", "latifolia",
            EnumLeafType.JUNGLE,
            new Color(0x88AF54), new Color(0xA3B850),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CITRUS,
            new Color(0x5B4B39)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLemon(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitLime);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    KeyLime(
            "citrus", "aurantifolia",
            EnumLeafType.JUNGLE,
            new Color(0x88AF54), new Color(0xA3B850),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CITRUS,
            new Color(0x5B4B39)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLemon(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitKeyLime);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Lowest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    FingerLime(
            "citrus", "australasica",
            EnumLeafType.JUNGLE,
            new Color(0x88AF54), new Color(0xA3B850),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CITRUS,
            new Color(0x5B4B39)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLemon(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitFingerLime);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.High.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Pomelo(
            "citrus", "maxima",
            EnumLeafType.JUNGLE,
            new Color(0x88AF54), new Color(0xA3B850),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CITRUS,
            new Color(0x5B4B39)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLemon(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitPomelo);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Grapefruit(
            "citrus", "paradisi",
            EnumLeafType.JUNGLE,
            new Color(0x88AF54), new Color(0xA3B850),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CITRUS,
            new Color(0x5B4B39)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLemon(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitGrapefruit);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Kumquat(
            "citrus", "margarita",
            EnumLeafType.JUNGLE,
            new Color(0x88AF54), new Color(0xA3B850),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CITRUS,
            new Color(0x5B4B39)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLemon(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitKumquat);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.High.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Citron(
            "citrus", "medica",
            EnumLeafType.JUNGLE,
            new Color(0x88AF54), new Color(0xA3B850),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CITRUS,
            new Color(0x5B4B39)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLemon(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitCitron);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.High.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Average.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    BuddhaHand(
            "citrus", "sarcodactylus",
            EnumLeafType.JUNGLE,
            new Color(0x88AF54), new Color(0xA3B850),
            EnumSaplingType.Fruit,
            EnumForestryWoodType.CITRUS,
            new Color(0x5B4B39)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLemon(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitBuddhaHand);
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },
    

    Banana(
            "musa", "sinensis",
            EnumLeafType.PALM,
            new Color(0xA1CD8E), new Color(0x44E500),
            EnumSaplingType.Default,
            EnumForestryWoodType.BANANA,
            new Color(0x85924F)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenBanana(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitBanana);
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Low.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
        }
    },

    RedBanana(
            "musa", "rubra",
            EnumLeafType.PALM,
            new Color(0xA1CD8E), new Color(0x44E500),
            EnumSaplingType.Default,
            EnumForestryWoodType.BANANA,
            new Color(0x85924F)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenBanana(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitRedBanana);
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
        }
    },

    Plantain(
            "musa", "paradisiaca",
            EnumLeafType.PALM,
            new Color(0xA1CD8E), new Color(0x44E500),
            EnumSaplingType.Default,
            EnumForestryWoodType.BANANA,
            new Color(0x85924F)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenBanana(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitPlantain);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Average.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
        }
    },

    Butternut(
            "juglans", "cinerea",
            EnumLeafType.DECIDUOUS,
            new Color(0x82B58C), new Color(0x82DD8C),
            EnumSaplingType.Default,
            EnumForestryWoodType.BUTTERNUT,
            new Color(0xB7ADA0)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenWalnut.Butternut(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitButternut);
            template.set(EnumTreeChromosome.GIRTH, ForestryAllele.Int.Int2.getAllele());
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Beech(
            "fagus", "sylvatica",
            EnumLeafType.DECIDUOUS,
            new Color(0x83A04C), new Color(0x83C64C),
            EnumSaplingType.Default,
            EnumForestryWoodType.BEECH,
            new Color(0xB2917E)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenBeech.CommonBeech(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitBeechnut);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Average.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    CopperBeech(
            "fagus", "purpurea",
            EnumLeafType.DECIDUOUS,
            new Color(0x801318), new Color(0xD15B4D),
            EnumSaplingType.Default,
            EnumForestryWoodType.BEECH,
            new Color(0xB2917E)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenBeech.CopperBeech(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitBeechnut);
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Slow.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Hazel(
            "Corylus", "avellana",
            EnumLeafType.DECIDUOUS,
            new Color(0x9BB552), new Color(0x9BE152),
            EnumSaplingType.Default,
            EnumForestryWoodType.HAZEL,
            new Color(0xAA986F)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree3.Hazel(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitHazelnut);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Average.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Low.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Sycamore(
            "ficus", "sycomorus",
            EnumLeafType.DECIDUOUS,
            new Color(0xA0A52F), new Color(0xB4D55C),
            EnumSaplingType.Default,
            EnumForestryWoodType.FIG,
            new Color(0x807357)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree3.Sycamore(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitFig);
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Lowest.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Pecan(
            "carya", "illinoinensis",
            EnumLeafType.DECIDUOUS,
            new Color(0x85B674), new Color(0x2C581B),
            EnumSaplingType.Default,
            EnumForestryWoodType.HICKORY,
            new Color(0x3E3530)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree3.Pecan(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitPecan);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Large.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Slow.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    DwarfHazel(
            "Corylus", "americana",
            EnumLeafType.DECIDUOUS,
            new Color(0x9BB552), new Color(0x9BE152),
            EnumSaplingType.Shrub,
            EnumForestryWoodType.HAZEL,
            new Color(0xAA986F)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenShrub.Shrub(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitHazelnut);
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Faster.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },
    

    Whitebeam(
            "sorbus", "aria",
            EnumLeafType.DECIDUOUS,
            new Color(0xBACE99), new Color(0x72863F),
            EnumSaplingType.Default,
            EnumForestryWoodType.WHITEBEAM,
            new Color(0x786A6D)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenSorbus.Whitebeam(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
        }
    },

    Hawthorn(
            "crataegus", "monogyna",
            EnumLeafType.DECIDUOUS,
            new Color(0x6BA84A), new Color(0x98B77B),
            EnumSaplingType.Default,
            EnumForestryWoodType.HAWTHORN,
            new Color(0x5F5745)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree3.Hawthorn(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Average.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }
    },

    Elm(
            "ulmus", "procera",
            EnumLeafType.DECIDUOUS,
            new Color(0x7C9048), new Color(0x7CBE48),
            EnumSaplingType.Default,
            EnumForestryWoodType.ELM,
            new Color(0x848386)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree3.Elm(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Average.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
        }
    },

    Elder(
            "sambucus", "nigra",
            EnumLeafType.DECIDUOUS,
            new Color(0xAEB873), new Color(0xE0E7BD),
            EnumSaplingType.Default,
            EnumForestryWoodType.ELDER,
            new Color(0xD8B874)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree3.Elder(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitElderberry);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.BERRY);
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Holly(
            "ilex", "aquifolium",
            EnumLeafType.DECIDUOUS,
            new Color(0x254B4C), new Color(0x6E9284),
            EnumSaplingType.Default,
            EnumForestryWoodType.HOLLY,
            new Color(0xB5AA85)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenHolly.Holly(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }
    },

    Hornbeam(
            "carpinus", "betulus",
            EnumLeafType.DECIDUOUS,
            new Color(0x96A71B), new Color(0x96DD1B),
            EnumSaplingType.Default,
            EnumForestryWoodType.HORNBEAM,
            new Color(0xA39276)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree3.Hornbeam(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Slow.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }
    },

    Sallow(
            "salix", "caprea",
            EnumLeafType.WILLOW,
            new Color(0xAEB323), new Color(0xB7EC25),
            EnumSaplingType.Default,
            EnumForestryWoodType.WILLOW,
            new Color(0xA19A95)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree3.Sallow(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Large.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }
    },
    AcornOak(
            "quercus", "robur",
            EnumLeafType.DECIDUOUS,
            new Color(0x66733E), new Color(0x9EA231),
            EnumSaplingType.Default,
            EnumVanillaWoodType.OAK,
            new Color(0x614D30)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree3.AcornOak(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitAcorn);
            template.set(EnumTreeChromosome.GIRTH, ForestryAllele.Int.Int2.getAllele());
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Large.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Low.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },
    Fir(
            "abies", "alba",
            EnumLeafType.CONIFERS,
            new Color(0x6F7C20), new Color(0x6FD120),
            EnumSaplingType.Default,
            EnumForestryWoodType.FIR,
            new Color(0x828382)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenFir.SilverFir(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Large.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Slow.getAllele());
        }
    },

    Cedar(
            "cedrus", "libani",
            EnumLeafType.CONIFERS,
            new Color(0x95A370), new Color(0x95E870),
            EnumSaplingType.Default,
            EnumForestryWoodType.CEDAR,
            new Color(0xAD764F)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenConifer.Cedar(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.GIRTH, ForestryAllele.Int.Int2.getAllele());
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Slower.getAllele());
        }
    },

    RedMaple(
            "acer", "ubrum",
            EnumLeafType.MAPLE,
            new Color(0xE82E17), new Color(0xE82E17),
            EnumSaplingType.Default,
            EnumForestryWoodType.MAPLE,
            new Color(0x8A8781)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenMaple.RedMaple(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.High.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }
    },

    BalsamFir(
            "abies", "balsamea",
            EnumLeafType.CONIFERS,
            new Color(0x74A07C), new Color(0x74A07C),
            EnumSaplingType.Default,
            EnumForestryWoodType.FIR,
            new Color(0x828382)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenFir.BalsamFir(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Slow.getAllele());
        }
    },

    LoblollyPine(
            "pinus", "taeda",
            EnumLeafType.CONIFERS,
            new Color(0x6F8A47), new Color(0x6F8A47),
            EnumSaplingType.Default,
            EnumForestryWoodType.PINE,
            new Color(0x735649)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenConifer.LoblollyPine(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Slow.getAllele());
        }
    },

    Locust(
            "robinia", "pseudoacacia",
            EnumLeafType.DECIDUOUS,
            new Color(0x887300), new Color(0x887300),
            EnumSaplingType.Default,
            EnumForestryWoodType.LOCUST,
            new Color(0xADACBC)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree2.Locust(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }
    },

    OldFustic(
            "maclura", "tinctoria",
            EnumLeafType.JUNGLE,
            new Color(0x687A50), new Color(0x687A50),
            EnumSaplingType.Default,
            EnumForestryWoodType.MACLURA,
            new Color(0x8B5734)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenJungle.OldFustic(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
        }
    },

    Brazilwood(
            "caesalpinia", "echinata",
            EnumLeafType.JUNGLE,
            new Color(0x607459), new Color(0x607459),
            EnumSaplingType.Default,
            EnumForestryWoodType.BRAZILWOOD,
            new Color(0x9E8068)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenJungle.Brazilwood(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Lower.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
        }
    },

    Logwood(
            "haematoxylum", "campechianum",
            EnumLeafType.JUNGLE,
            new Color(0x889F6B), new Color(0x889F6B),
            EnumSaplingType.Default,
            EnumForestryWoodType.LOGWOOD,
            new Color(0xF9E2D2)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenJungle.Logwood(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Average.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
        }
    },

    Rosewood(
            "dalbergia", "latifolia",
            EnumLeafType.JUNGLE,
            new Color(0x879B22), new Color(0x879B22),
            EnumSaplingType.Default,
            EnumForestryWoodType.ROSEWOOD,
            new Color(0x998666)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenJungle.Rosewood(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lowest.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
        }
    },

    Purpleheart(
            "peltogyne", "spp",
            EnumLeafType.JUNGLE,
            new Color(0x778F55), new Color(0x778F55),
            EnumSaplingType.Default,
            EnumForestryWoodType.PURPLEHEART,
            new Color(0x9392A2)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenJungle.Purpleheart(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Large.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
        }
    },

    Iroko(
            "milicia", "excelsa",
            EnumLeafType.DECIDUOUS,
            new Color(0xAFC86C), new Color(0xAFC86C),
            EnumSaplingType.Default,
            EnumForestryWoodType.IROKO,
            new Color(0x605C5B)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree2.Iroko(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Average.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }
    },

    RoseGum(
            "eucalyptus", "grandis",
            EnumLeafType.JUNGLE,
            new Color(0x9CA258), new Color(0x9CA258),
            EnumSaplingType.Default,
            EnumForestryWoodType.EUCALYPTUS,
            new Color(0xEADEDA)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenEucalyptus.RoseGum(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Largest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Lower.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Slowest.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
        }
    },

    SwampGum(
            "eucalyptus", "grandis",
            EnumLeafType.JUNGLE,
            new Color(0xA2C686), new Color(0xA2C686),
            EnumSaplingType.Default,
            EnumForestryWoodType.EUCALYPTUS2,
            new Color(0x867E65)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenEucalyptus.SwampGum(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.GIRTH, ForestryAllele.Int.Int2.getAllele());
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Largest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Lowest.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Slower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
        }
    },

    Box(
            "boxus", "sempervirens",
            EnumLeafType.DECIDUOUS,
            new Color(0x72996D), new Color(0x72996D),
            EnumSaplingType.Default,
            EnumForestryWoodType.BOX,
            new Color(0xAB6F57)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree2.Box(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Faster.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }
    },

    MonkeyPuzzle(
            "araucaria", "araucana",
            EnumLeafType.CONIFERS,
            new Color(0x576158), new Color(0x576158),
            EnumSaplingType.Default,
            EnumForestryWoodType.PINE,
            new Color(0x735649)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenConifer.MonkeyPuzzle(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.GIRTH, ForestryAllele.Int.Int2.getAllele());
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Average.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Lower.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }
    },

    RainbowGum(
            "eucalyptus", "deglupta",
            EnumLeafType.JUNGLE,
            new Color(0xB7F025), new Color(0xB7F025),
            EnumSaplingType.Default,
            EnumForestryWoodType.EUCALYPTUS3,
            new Color(0x6CB03F)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenEucalyptus.RainbowGum(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }
    },

    PinkIvory(
            "berchemia", "zeyheri",
            EnumLeafType.DECIDUOUS,
            new Color(0x7C9159), new Color(0x7C9159),
            EnumSaplingType.Default,
            EnumForestryWoodType.PINKIVORY,
            new Color(0x7F6554)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenExtraTree(tree, 5, 3);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }
    },
    
    Olive(
            "olea", "europaea",
            EnumLeafType.DECIDUOUS,
            new Color(0x3C4834), new Color(0x3C4834),
            EnumSaplingType.Default,
            EnumForestryWoodType.OLIVE,
            new Color(0x7B706A)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree2.Olive(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitOlive);
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Cinnamon(
            "cinnamomum", "cassia",
            EnumLeafType.JUNGLE,
            new Color(0x738E0B), new Color(0x738E0B),
            EnumSaplingType.Default,
            EnumForestryWoodType.CINNAMON,
            new Color(0x86583C)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLazy.Tree(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Average.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }
    },

    Coconut(
            "cocous", "nucifera",
            EnumLeafType.PALM,
            new Color(0x649923), new Color(0x649923),
            EnumSaplingType.Default,
            EnumVanillaWoodType.JUNGLE,
            new Color(0x53411A)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPalm.Coconut(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitCoconut);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Small.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
        }
    },

    Cashew(
            "anacardium", "occidentale",
            EnumLeafType.JUNGLE,
            new Color(0xABB962), new Color(0xABB962),
            EnumSaplingType.Default,
            EnumVanillaWoodType.JUNGLE,
            new Color(0x53411A)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLazy.Tree(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitCashew);
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },
    

    Allspice(
            "pimenta", "dioica",
            EnumLeafType.JUNGLE,
            new Color(0x7C9724), new Color(0x7C9724),
            EnumSaplingType.Default,
            EnumVanillaWoodType.JUNGLE,
            new Color(0x53411A)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLazy.Tree(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitAllspice);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.High.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Chilli(
            "capsicum", "annuum",
            EnumLeafType.JUNGLE,
            new Color(0x2A9F01), new Color(0x2A9F01),
            EnumSaplingType.Default,
            EnumVanillaWoodType.JUNGLE,
            new Color(0x53411A)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLazy.Tree(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitChilli);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Higher.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    StarAnise(
            "illicium", "verum",
            EnumLeafType.JUNGLE,
            new Color(0x7FC409), new Color(0x7FC409),
            EnumSaplingType.Default,
            EnumVanillaWoodType.JUNGLE,
            new Color(0x53411A)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLazy.Tree(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitStarAnise);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Average.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.High.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Mango(
            "mangifera", "indica",
            EnumLeafType.JUNGLE,
            new Color(0x87B574), new Color(0x87B574),
            EnumSaplingType.Default,
            EnumVanillaWoodType.JUNGLE,
            new Color(0x53411A)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTropical.Mango(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitMango);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Starfruit(
            "averrhoa", "carambola",
            EnumLeafType.JUNGLE,
            new Color(0x6DA92D), new Color(0x6DA92D),
            EnumSaplingType.Default,
            EnumVanillaWoodType.JUNGLE,
            new Color(0x53411A)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLazy.Tree(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitStarfruit);
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Candlenut(
            "aleurites", "moluccana",
            EnumLeafType.DECIDUOUS,
            new Color(0x8AA36C), new Color(0x8AA36C),
            EnumSaplingType.Default,
            EnumVanillaWoodType.JUNGLE,
            new Color(0x53411A)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLazy.Tree(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitCandlenut);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Lowest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Low.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },


    Avocado(
            "persea", "americana",
            EnumLeafType.JUNGLE,
            new Color(0x96A375), new Color(0x96A375),
            EnumSaplingType.Default,
            EnumVanillaWoodType.JUNGLE,
            new Color(0x53411A)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLazy.Tree(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitAvocado);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Nutmeg(
            "myristica", "fragrans",
            EnumLeafType.JUNGLE,
            new Color(0x488D4C), new Color(0x488D4C),
            EnumSaplingType.Default,
            EnumVanillaWoodType.JUNGLE,
            new Color(0x53411A)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenLazy.Tree(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitNutmeg);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.High.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },


    Rowan(
            "sorbus", "aucuparia",
            EnumLeafType.DECIDUOUS,
            new Color(0x9EC79B), new Color(0x9EE8B2),
            EnumSaplingType.Default,
            EnumForestryWoodType.ROWAN,
            new Color(0xB6B09B)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenSorbus.Rowan(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Larger.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.BERRY);
        }
    },

    Hemlock(
            "tsuga", "heterophylla",
            EnumLeafType.CONIFERS,
            new Color(0x5CAC72), new Color(0x5CD172),
            EnumSaplingType.Default,
            EnumForestryWoodType.HEMLOCK,
            new Color(0xADA39B)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenConifer.WesternHemlock(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Average.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Slower.getAllele());
            template.set(EnumTreeChromosome.GIRTH, ForestryAllele.Int.Int2.getAllele());
        }
    },

    Ash(
            "fraxinus", "excelsior",
            EnumLeafType.DECIDUOUS,
            new Color(0x488E2B), new Color(0x48E42B),
            EnumSaplingType.Default,
            EnumForestryWoodType.ASH,
            new Color(0x898982)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenAsh.CommonAsh(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }
    },

    Alder(
            "alnus", "glutinosa",
            EnumLeafType.DECIDUOUS,
            new Color(0x698A33), new Color(0x69AE33),
            EnumSaplingType.Default,
            EnumForestryWoodType.ALDER,
            new Color(0xC6C0B8)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenAlder.CommonAlder(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }
    },

    Aspen(
            "populus", "tremula",
            EnumLeafType.DECIDUOUS,
            new Color(0x8ACC37), new Color(0x8AE18F),
            EnumSaplingType.Default,
            EnumForestryWoodType.POPLAR,
            new Color(0x8CA687)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenPoplar.Aspen(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }
    },

    Yew(
            "taxus", "baccata",
            EnumLeafType.CONIFERS,
            new Color(0x948A4D), new Color(0x94AE4D),
            EnumSaplingType.Default,
            EnumForestryWoodType.YEW,
            new Color(0xD1BBC1)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenConifer.Yew(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Large.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
        }
    },

    Cypress(
            "chamaecyparis", "lawsoniana",
            EnumLeafType.CONIFERS,
            new Color(0x89C9A7), new Color(0x89DDC6),
            EnumSaplingType.Poplar,
            EnumForestryWoodType.CYPRESS,
            new Color(0x9A8483)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenConifer.Cypress(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Larger.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Slow.getAllele());
        }
    },

    DouglasFir(
            "pseudotsuga", "menziesii",
            EnumLeafType.CONIFERS,
            new Color(0x99B582), new Color(0x99D1AA),
            EnumSaplingType.Default,
            EnumForestryWoodType.FIR,
            new Color(0x828382)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenFir.DouglasFir(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.GIRTH, ForestryAllele.Int.Int2.getAllele());
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Larger.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Slower.getAllele());
        }
    },

    Sweetgum(
            "liquidambar", "styraciflua",
            EnumLeafType.DECIDUOUS,
            new Color(0x8B8762), new Color(0x8B8762),
            EnumSaplingType.Default,
            EnumForestryWoodType.SWEETGUM,
            new Color(0xA1A19C)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree2.Sweetgum(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(
                    EnumTreeChromosome.HEIGHT,
                    ForestryAllele.TreeHeight.Average.getAllele()
            );
            template.set(
                    EnumTreeChromosome.FERTILITY,
                    ForestryAllele.Saplings.High.getAllele()
            );
            template.set(
                    EnumTreeChromosome.YIELD,
                    ForestryAllele.Yield.Low.getAllele()
            );
            template.set(
                    EnumTreeChromosome.SAPPINESS,
                    ForestryAllele.Sappiness.Average.getAllele()
            );
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(
                    AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts")
            );
        }
    },

    Pear(
            "pyrus", "communis",
            EnumLeafType.DECIDUOUS,
            new Color(0x5E8826), new Color(0x5E8826),
            EnumSaplingType.Default,
            EnumForestryWoodType.PEAR,
            new Color(0xA89779)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree2.Pear(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitPear);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.High.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    OsangeOrange(
            "maclura", "pomifera",
            EnumLeafType.JUNGLE,
            new Color(0x687A50), new Color(0x687A50),
            EnumSaplingType.Default,
            EnumForestryWoodType.MACLURA,
            new Color(0x8B5734)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenJungle.OsangeOrange(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
        	template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitOsageOrange);
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Lower.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.pomes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(EnumFruitFamily.CITRUS);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Gingko(
            "ginkgo", "biloba",
            EnumLeafType.JUNGLE,
            new Color(0x719651), new Color(0x719651),
            EnumSaplingType.Default,
            EnumForestryWoodType.GINGKO,
            new Color(0xADAE9C)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree2.Gingko(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitGingkoNut);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Large.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Lower.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Brazilnut(
            "bertholletia", "excelsa",
            EnumLeafType.JUNGLE,
            new Color(0x7C8F7B), new Color(0x7C8F7B),
            EnumSaplingType.Default,
            EnumVanillaWoodType.JUNGLE,
            new Color(0x53411A)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenJungle.BrazilNut(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitBrazilNut);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Larger.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Low.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Clove(
            "syzygium", "aromaticum",
            EnumLeafType.DECIDUOUS,
            new Color(0x7A821F), new Color(0x7A821F),
            EnumSaplingType.Default,
            EnumForestryWoodType.SYZGIUM,
            new Color(0xAB6F57)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenTree2.Clove(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitClove);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.High.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Coffee(
            "coffea", "arabica",
            EnumLeafType.JUNGLE,
            new Color(0x6F9065), new Color(0x6F9065),
            EnumSaplingType.Default,
            EnumVanillaWoodType.JUNGLE,
            new Color(0x53411A)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenJungle.Coffee(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitCoffee);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Large.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fast.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.jungle"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Blackcurrant(
            "ribes", "nigrum",
            EnumLeafType.DECIDUOUS,
            new Color(0xA6DA5C), new Color(0xA6DA5C),
            EnumSaplingType.Shrub,
            EnumForestryWoodType.SHRUB_LOG,
            new Color(0xFFFFFF)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenShrub.Shrub(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitBlackcurrant);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Faster.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.BERRY);
            species.setRarity(0.0025F);
            species.setGrowthProvider(new ClimateGrowthProvider(
                    EnumTemperature.NORMAL, EnumTolerance.BOTH_1,
                    EnumHumidity.NORMAL, EnumTolerance.NONE
            ));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Redcurrant(
            "ribes", "rubrum",
            EnumLeafType.DECIDUOUS,
            new Color(0x74AC00), new Color(0x74AC00),
            EnumSaplingType.Shrub,
            EnumForestryWoodType.SHRUB_LOG,
            new Color(0xFFFFFF)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenShrub.Shrub(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitRedcurrant);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Average.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Faster.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.BERRY);
            species.setRarity(0.0025F);
            species.setGrowthProvider(new ClimateGrowthProvider(
                    EnumTemperature.NORMAL, EnumTolerance.BOTH_1,
                    EnumHumidity.NORMAL, EnumTolerance.NONE
            ));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Blackberry(
            "rubus", "fruticosus",
            EnumLeafType.DECIDUOUS,
            new Color(0x92C15B), new Color(0x92C15B),
            EnumSaplingType.Shrub,
            EnumForestryWoodType.SHRUB_LOG,
            new Color(0xFFFFFF)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenShrub.Shrub(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitBlackberry);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.High.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Faster.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.BERRY);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Raspberry(
            "rubus", "idaeus",
            EnumLeafType.DECIDUOUS,
            new Color(0x83B96E), new Color(0x83B96E),
            EnumSaplingType.Shrub,
            EnumForestryWoodType.SHRUB_LOG,
            new Color(0xFFFFFF)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenShrub.Shrub(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitRaspberry);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Faster.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.BERRY);
            species.setRarity(0.0025F);
            species.setGrowthProvider(new ClimateGrowthProvider(
                    EnumTemperature.NORMAL, EnumTolerance.BOTH_1,
                    EnumHumidity.NORMAL, EnumTolerance.NONE
            ));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Blueberry(
            "vaccinium", "corymbosum",
            EnumLeafType.DECIDUOUS,
            new Color(0x72C750), new Color(0x72C750),
            EnumSaplingType.Shrub,
            EnumForestryWoodType.SHRUB_LOG,
            new Color(0xFFFFFF)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenShrub.Shrub(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitBlueberry);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Average.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Faster.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.BERRY);
            species.setRarity(0.0025F);
            species.setGrowthProvider(new ClimateGrowthProvider(
                    EnumTemperature.NORMAL, EnumTolerance.BOTH_1,
                    EnumHumidity.NORMAL, EnumTolerance.NONE
            ));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Cranberry(
            "vaccinium", "oxycoccos",
            EnumLeafType.DECIDUOUS,
            new Color(0x96D179), new Color(0x96D179),
            EnumSaplingType.Shrub,
            EnumForestryWoodType.SHRUB_LOG,
            new Color(0xFFFFFF)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenShrub.Shrub(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitCranberry);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Average.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.High.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Faster.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.BERRY);
            species.setRarity(0.0025F);
            species.setGrowthProvider(new ClimateGrowthProvider(
                    EnumTemperature.NORMAL, EnumTolerance.BOTH_1,
                    EnumHumidity.NORMAL, EnumTolerance.NONE
            ));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Juniper(
            "juniperus", "communis",
            EnumLeafType.CONIFERS,
            new Color(0x90B149), new Color(0x90B149),
            EnumSaplingType.Shrub,
            EnumForestryWoodType.SHRUB_LOG,
            new Color(0xFFFFFF)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenShrub.Shrub(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitJuniper);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Low.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Low.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Faster.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.BERRY);
            species.setRarity(0.0025F);
            species.setGrowthProvider(new ClimateGrowthProvider(
                    EnumTemperature.NORMAL, EnumTolerance.BOTH_1,
                    EnumHumidity.NORMAL, EnumTolerance.NONE
            ));
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    Gooseberry(
            "ribes", "grossularia",
            EnumLeafType.DECIDUOUS,
            new Color(0x79BB00), new Color(0x79BB00),
            EnumSaplingType.Shrub,
            EnumForestryWoodType.SHRUB_LOG,
            new Color(0xFFFFFF)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenShrub.Shrub(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitGooseberry);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smallest.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.High.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.High.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Faster.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.BERRY);
        }

        @Override
        public boolean hasFruitLeaves() {
            return true;
        }
    },

    GoldenRaspberry(
            "rubus", "occidentalis",
            EnumLeafType.DECIDUOUS,
            new Color(0x83B96E), new Color(0x83B96E),
            EnumSaplingType.Shrub,
            EnumForestryWoodType.SHRUB_LOG,
            new Color(0xFFFFFF)
    ) {
        @Override
        public WorldGenBase getWorldGenerator(ITreeGenData tree) {
            return new WorldGenShrub.Shrub(tree);
        }

        @Override
        protected void setExtraTreeAlleles(AlleleTemplate template) {
            template.set(EnumTreeChromosome.FRUITS, AlleleFruits.fruitGoldenRaspberry);
            template.set(EnumTreeChromosome.HEIGHT, ForestryAllele.TreeHeight.Smaller.getAllele());
            template.set(EnumTreeChromosome.FERTILITY, ForestryAllele.Saplings.Low.getAllele());
            template.set(EnumTreeChromosome.YIELD, ForestryAllele.Yield.Average.getAllele());
            template.set(EnumTreeChromosome.SAPPINESS, ForestryAllele.Sappiness.Lower.getAllele());
            template.set(EnumTreeChromosome.MATURATION, ForestryAllele.Maturation.Fastest.getAllele());
        }

        @Override
        protected void setSpeciesProperties(IAlleleTreeSpeciesBuilder species) {
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.prunes"));
            species.addFruitFamily(AlleleManager.alleleRegistry.getFruitFamily("forestry.nuts"));
            species.addFruitFamily(EnumFruitFamily.BERRY);
            species.setRarity(0.0025F);
            species.setGrowthProvider(new ClimateGrowthProvider(
                    EnumTemperature.NORMAL, EnumTolerance.BOTH_1,
                    EnumHumidity.NORMAL, EnumTolerance.NONE
            ));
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
	    initTrees(true);

	    registerExtraTreeMutations();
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
	

private static void registerExtraTreeMutations() {
    // Citrus mutations
    KeyLime.registerMutation(Cherry, Lemon, 10);
    FingerLime.registerMutation(KeyLime, Lemon, 10);
    Pomelo.registerMutation(Cherry, Lemon, 10);
    Manderin.registerMutation(Pomelo, Cherry, 10);
    Citron.registerMutation(Pomelo, Lemon, 10);
    Kumquat.registerMutation(Manderin, Cherry, 10);
    Orange.registerMutation(Pomelo, Manderin, 10);
    BuddhaHand.registerMutation(Citron, Manderin, 10);
    Tangerine.registerMutation(Kumquat, Manderin, 10);
    Satsuma.registerMutation(Kumquat, Manderin, 10);
    Grapefruit.registerMutation(Pomelo, Orange, 10);
    Lime.registerMutation(Pomelo, KeyLime, 10);
    
    // Apple mutations
    OrchardApple.registerMutation(Oak, Cherry, 10);
    SweetCrabapple.registerMutation(OrchardApple, Maple, 10);
    FloweringCrabapple.registerMutation(OrchardApple, SweetCrabapple, 10);
    PrairieCrabapple.registerMutation(OrchardApple, Birch, 10);

    // Stone-fruit mutations
    Blackthorn.registerMutation(Plum, OrchardApple, 10);
    CherryPlum.registerMutation(Plum, Cherry, 10);
    Peach.registerMutation(Plum, Chestnut, 10);
    Nectarine.registerMutation(Plum, Peach, 10);
    Apricot.registerMutation(Plum, Peach, 10);
    Almond.registerMutation(Plum, Walnut, 10);
    WildCherry.registerMutation(Lime, Cherry, 10);
    SourCherry.registerMutation(Willow, Cherry, 10);
    BlackCherry.registerMutation(Ebony, Cherry, 10);
    
    // Banana mutations
    Banana.registerMutation(Balsa, Jungle, 10);
    RedBanana.registerMutation(Banana, Kapok, 10);
    Plantain.registerMutation(Banana, Teak, 10);

    // Woodland mutations
    Beech.registerMutation(Birch, Oak, 10);
    Alder.registerMutation(Birch, Beech, 10);
    Aspen.registerMutation(Alder, Beech, 10);
    Rowan.registerMutation(Aspen, Alder, 10);
    Hazel.registerMutation(Beech, Aspen, 10);
    Hawthorn.registerMutation(Beech, Rowan, 10);
    Elder.registerMutation(Alder, Aspen, 10);
    Holly.registerMutation(Alder, Rowan, 10);
    Sallow.registerMutation(Willow, Aspen, 10);
    Pecan.registerMutation(Beech, Birch, 10);
    CopperBeech.registerMutation(Beech, Spruce, 10);
    
    // Ash and woodland mutations
    Ash.registerMutation(Lime, Spruce, 10);
    Whitebeam.registerMutation(Ash, Birch, 10);
    Elm.registerMutation(Ash, Pine, 10);
    Hornbeam.registerMutation(Ash, Larch, 10);
    Sycamore.registerMutation(Ash, Maple, 10);

    // Conifer mutations
    Yew.registerMutation(Larch, Spruce, 10);
    BalsamFir.registerMutation(Larch, Alder, 10);
    Fir.registerMutation(Pine, BalsamFir, 10);

    Hemlock.registerMutation(Pine, Fir, 10)
            .addMutationCondition(new MutationConditionMinimumHeight(80));

    Cedar.registerMutation(Fir, Larch, 10)
            .addMutationCondition(new MutationConditionMinimumHeight(60));

    DouglasFir.registerMutation(Fir, Spruce, 10)
            .addMutationCondition(new MutationConditionMinimumHeight(60));

    Cypress.registerMutation(Pine, Spruce, 10);
    LoblollyPine.registerMutation(Pine, Spruce, 10);
    
    // Walnut and nut-tree mutations
    Butternut.registerMutation(Walnut, Cherry, 10);
    AcornOak.registerMutation(Walnut, Oak, 10);

    // Olive and maple mutations
    Olive.registerMutation(Cherry, Alder, 10);
    RedMaple.registerMutation(Maple, Lime, 10);
    Sweetgum.registerMutation(Maple, Larch, 10);

    // Other woodland mutations
    Locust.registerMutation(Balsa, Lime, 10);
    Iroko.registerMutation(Balsa, Teak, 10);
    Pear.registerMutation(OrchardApple, Birch, 10);
    
 // Tropical timber mutations
    OldFustic.registerMutation(Ebony, Teak, 10);
    OsangeOrange.registerMutation(OldFustic, Kapok, 10);
    Brazilwood.registerMutation(Ebony, Teak, 10);
    Purpleheart.registerMutation(Brazilwood, Kapok, 10);
    Rosewood.registerMutation(Ebony, Teak, 10);
    Logwood.registerMutation(Rosewood, Kapok, 10);
    Gingko.registerMutation(Wenge, Lime, 10);
    Brazilnut.registerMutation(Beech, Jungle, 10);
    RoseGum.registerMutation(Balsa, Jungle, 10);
    SwampGum.registerMutation(RoseGum, Mahogony, 10);
    Clove.registerMutation(Coffee, Teak, 10);
    Coffee.registerMutation(Cherry, Jungle, 10);
    Box.registerMutation(Holly, Alder, 10);
    MonkeyPuzzle.registerMutation(Hemlock, Jungle, 10);
    RainbowGum.registerMutation(RoseGum, Balsa, 10);
    PinkIvory.registerMutation(RoseGum, Brazilwood, 10);
    Cinnamon.registerMutation(Teak, Rosewood, 10);
    
 // Berry and fruit mutations
    Raspberry.registerMutation(Cherry, Elder, 10);
    Redcurrant.registerMutation(Cherry, Elder, 10);
    Blackcurrant.registerMutation(BlackCherry, Redcurrant, 10);
    Blackberry.registerMutation(BlackCherry, Raspberry, 10);
    Blueberry.registerMutation(Blackberry, Raspberry, 10);
    Cranberry.registerMutation(Blackberry, CherryPlum, 10);
    Juniper.registerMutation(Raspberry, Fir, 10);
    Gooseberry.registerMutation(Raspberry, Lime, 10);
    GoldenRaspberry.registerMutation(Raspberry, Orange, 10);
    
 // Tropical fruit, nut, and spice mutations
    Coconut.registerMutation(Balsa, Brazilnut, 10);
    Cashew.registerMutation(Teak, Oak, 10);
    Avocado.registerMutation(Wenge, Oak, 10);
    Nutmeg.registerMutation(Teak, Clove, 10);
    Allspice.registerMutation(Teak, Clove, 10);
    StarAnise.registerMutation(Allspice, Clove, 10);
    Mango.registerMutation(Jungle, Orange, 10);
    Starfruit.registerMutation(StarAnise, Mango, 10);
    Candlenut.registerMutation(Hazel, Gingko, 10);
    Chilli.registerMutation(Hazel, Gingko, 10);
    DwarfHazel.registerMutation(Hazel, Alder, 10);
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
						new LeafProvider()
						);

		setSpeciesProperties(speciesBuilder);
		species = speciesBuilder.build();
		classification.addMemberSpecies(species);
	}

	public String getName() {
		return name().toLowerCase(Locale.ENGLISH);
	}

	/**
	 * Returns whether this species was migrated from Extra Trees.
	 */
	public boolean isExtraTree() {
		return extraTreeData != null;
	}

	/**
	 * Returns the original leaf tint used by Extra Trees germling models.
	 */
	public Color getLeafColor() {
		if (extraTreeData == null) {
			throw new IllegalStateException(
					"Tree species has no Extra Trees leaf color: " + name()
			);
		}

		return extraTreeData.leafColor();
	}

	/**
	 * Returns the original wood tint used by Extra Trees germling models.
	 */
	public Color getWoodColor() {
		if (extraTreeData == null) {
			throw new IllegalStateException(
					"Tree species has no Extra Trees wood color: " + name()
			);
		}

		return extraTreeData.woodColor();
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
				tree.addFruitFamily(EnumFruitFamily.CITRUS);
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
