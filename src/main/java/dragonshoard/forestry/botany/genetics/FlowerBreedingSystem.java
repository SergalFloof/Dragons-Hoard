package dragonshoard.forestry.botany.genetics;


import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.texture.ForestryCoreTexture;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.botany.BotanyAPI;
import dragonshoard.forestry.api.botany.genetics.EnumFlowerChromosome;
import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.api.botany.genetics.EnumFlowerStage;
import dragonshoard.forestry.api.botany.genetics.IBotanistTracker;
import dragonshoard.forestry.api.core.genetics.IFieldKitPlugin;
import dragonshoard.forestry.api.core.gui.IPoint;
import dragonshoard.forestry.api.core.gui.ITexture;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.IMutation;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.genetics.ISpeciesType;
import dragonshoard.forestry.botany.core.BotanyCore;
import dragonshoard.forestry.core.genetics.BreedingSystem;
import dragonshoard.forestry.core.genetics.ForestryAllele;
import dragonshoard.forestry.core.genetics.Tolerance;
import dragonshoard.forestry.core.gui.resource.textures.StandardTexture;
import dragonshoard.forestry.core.render.ForestryResourceManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;

public class FlowerBreedingSystem extends BreedingSystem {
	public FlowerBreedingSystem() {
		iconUndiscovered = ForestryResourceManager.getInstance().getUndiscoveredBeeSprite();
		iconDiscovered = ForestryResourceManager.getInstance().getDiscoveredBeeSprite();
	}

	@Override
	public float getChance(IMutation mutation, Player player, IAlleleSpecies firstSpecies, IAlleleSpecies secondSpecies) {
		return mutation.getBaseChance();
	}

	@Override
	public ISpeciesRoot getSpeciesRoot() {
		return BotanyAPI.flowerRoot;
	}

	@Override
	public int getColour() {
		return 14563127;
	}

	@Override
	public Class<? extends IBreedingTracker> getTrackerClass() {
		return IBotanistTracker.class;
	}

	@Override
	public String getAlleleName(IChromosomeType chromosome, IAllele allele) {
		if (chromosome == EnumFlowerChromosome.FERTILITY) {
			if (allele.getUID().contains("Low")) {
				return Translator.translateToLocal("binniecore.allele.fertility.low");
			}
			if (allele.getUID().contains("Normal")) {
				return Translator.translateToLocal("binniecore.allele.fertility.normal");
			}
			if (allele.getUID().contains("High")) {
				return Translator.translateToLocal("binniecore.allele.fertility.high");
			}
			if (allele.getUID().contains("Maximum")) {
				return Translator.translateToLocal("binniecore.allele.fertility.maximum");
			}
		}
		return super.getAlleleName(chromosome, allele);
	}

	@Override
	public boolean isDNAManipulable(ItemStack member) {
		ISpeciesType type = getSpeciesRoot().getType(member);
		return type != null && isDNAManipulable(type);
	}

	@Override
	public boolean isDNAManipulable(ISpeciesType type) {
		return type == EnumFlowerStage.POLLEN;
	}

	@Override
	public IIndividual getConversion(ItemStack stack) {
		return BotanyCore.getFlowerRoot().getConversion(stack);
	}

	@Override
	public ISpeciesType[] getActiveTypes() {
		return new ISpeciesType[]{EnumFlowerStage.FLOWER, EnumFlowerStage.POLLEN, EnumFlowerStage.SEED};
	}

	@Override
	public void addExtraAlleles(IChromosomeType chromosome, TreeSet<IAllele> alleles) {
		switch ((EnumFlowerChromosome) chromosome) {
			case FERTILITY:
				for (ForestryAllele.Fertility fertility : ForestryAllele.Fertility.values()) {
					alleles.add(fertility.getAllele());
				}
				break;

			case LIFESPAN:
				for (ForestryAllele.Lifespan lifespan : ForestryAllele.Lifespan.values()) {
					alleles.add(lifespan.getAllele());
				}
				break;

			case HUMIDITY_TOLERANCE:
			case PH_TOLERANCE:
			case TEMPERATURE_TOLERANCE:
				for (Tolerance tolerance : Tolerance.values()) {
					alleles.add(tolerance.getAllele());
				}
				break;

			case PRIMARY:
			case SECONDARY:
			case STEM:
				for (EnumFlowerColor color : EnumFlowerColor.values()) {
					alleles.add(color.getFlowerColorAllele());
				}
				break;

			case SAPPINESS:
				for (ForestryAllele.Sappiness sappiness : ForestryAllele.Sappiness.values()) {
					alleles.add(sappiness.getAllele());
				}
				break;

			case TERRITORY:
				for (ForestryAllele.Territory territory : ForestryAllele.Territory.values()) {
					alleles.add(territory.getAllele());
				}
				break;
		}
	}

	@Override
	public IFieldKitPlugin getFieldKitPlugin() {
		return new FieldKitPlugin();
	}

	private static class FieldKitPlugin implements IFieldKitPlugin {
		@Override
		public Map<IChromosomeType, IPoint> getChromosomePickerPositions() {
			Map<IChromosomeType, IPoint> positions = new HashMap<>();
			positions.put(EnumFlowerChromosome.SPECIES, new Point(35, 81));
			positions.put(EnumFlowerChromosome.PRIMARY, new Point(36, 28));
			positions.put(EnumFlowerChromosome.SECONDARY, new Point(27, 13));
			positions.put(EnumFlowerChromosome.FERTILITY, new Point(47, 15));
			positions.put(EnumFlowerChromosome.TERRITORY, new Point(54, 31));
			positions.put(EnumFlowerChromosome.EFFECT, new Point(15, 55));
			positions.put(EnumFlowerChromosome.LIFESPAN, new Point(23, 38));
			positions.put(EnumFlowerChromosome.TEMPERATURE_TOLERANCE, new Point(17, 77));
			positions.put(EnumFlowerChromosome.HUMIDITY_TOLERANCE, new Point(52, 51));
			positions.put(EnumFlowerChromosome.PH_TOLERANCE, new Point(54, 80));
			positions.put(EnumFlowerChromosome.SAPPINESS, new Point(41, 42));
			positions.put(EnumFlowerChromosome.STEM, new Point(37, 63));
			return positions;
		}

		@Override
		public ITexture getTypeTexture() {
			return new StandardTexture(0, 96, 96, 96, ForestryCoreTexture.GUI_BREEDING);
		}
	}
}
