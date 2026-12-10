package dragonshoard.forestry.apiculture.genetics;

import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.texture.ForestryCoreTexture;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeChromosome;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.apiculture.IApiaristTracker;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeMutation;
import dragonshoard.forestry.api.core.genetics.IFieldKitPlugin;
import dragonshoard.forestry.api.core.gui.IPoint;
import dragonshoard.forestry.api.core.gui.ITexture;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.IMutation;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.genetics.ISpeciesType;
import dragonshoard.forestry.core.genetics.BreedingSystem;
import dragonshoard.forestry.core.genetics.ForestryAllele;
import dragonshoard.forestry.core.genetics.Tolerance;
import dragonshoard.forestry.core.genetics.VirtualBeeHousing;
import dragonshoard.forestry.core.gui.resource.textures.StandardTexture;
import dragonshoard.forestry.core.render.ForestryResourceManager;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;

public class BeeBreedingSystem extends BreedingSystem {

	public BeeBreedingSystem() {
		this.iconUndiscovered = ForestryResourceManager.getInstance().getUndiscoveredBeeSprite();
		this.iconDiscovered = ForestryResourceManager.getInstance().getDiscoveredBeeSprite();
	}

	@Override
	public float getChance(final IMutation mutation, final Player player, final IAlleleSpecies firstSpecies, final IAlleleSpecies secondSpecies) {
		return ((IBeeMutation) mutation).
			getChance(new VirtualBeeHousing(player),
				(IAlleleBeeSpecies) firstSpecies,
				(IAlleleBeeSpecies) secondSpecies,
				(IBeeGenome) this.getSpeciesRoot().
					templateAsGenome(this.getSpeciesRoot().getTemplate(firstSpecies)),
				(IBeeGenome) this.getSpeciesRoot().templateAsGenome(this.getSpeciesRoot().getTemplate(secondSpecies))
			);
	}

	@Override
	public ISpeciesRoot getSpeciesRoot() {
		return BeeManager.beeRoot;
	}

	@Override
	public int getColour() {
		return 16767232;
	}

	@Override
	public Class<? extends IBreedingTracker> getTrackerClass() {
		return IApiaristTracker.class;
	}

	@Override
	public String getAlleleName(final IChromosomeType chromosome, final IAllele allele) {
		if (chromosome == EnumBeeChromosome.FERTILITY) {
			if (allele.getUID().contains("Low")) {
				return Translator.translateToLocal("dragonshoard.forestry.allele.fertility.low");
			}
			if (allele.getUID().contains("Normal")) {
				return Translator.translateToLocal("dragonshoard.forestry.allele.fertility.normal");
			}
			if (allele.getUID().contains("High")) {
				return Translator.translateToLocal("dragonshoard.forestry.allele.fertility.high");
			}
			if (allele.getUID().contains("Maximum")) {
				return Translator.translateToLocal("dragonshoard.forestry.allele.fertility.maximum");
			}
		}
		return super.getAlleleName(chromosome, allele);
	}

	@Override
	public boolean isDNAManipulable(final ItemStack member) {
		ISpeciesType type = this.getSpeciesRoot().getType(member);
		return isDNAManipulable(type);
	}

	@Override
	public boolean isDNAManipulable(@Nullable ISpeciesType type) {
		return type == EnumBeeType.LARVAE;
	}

	@Override
	public ISpeciesType[] getActiveTypes() {
		return new ISpeciesType[]{EnumBeeType.DRONE, EnumBeeType.PRINCESS, EnumBeeType.QUEEN, EnumBeeType.LARVAE};
	}

	@Override
	public void addExtraAlleles(final IChromosomeType chromosome, final TreeSet<IAllele> alleles) {
		switch ((EnumBeeChromosome) chromosome) {
			case FERTILITY: {
				for (final ForestryAllele.Fertility a : ForestryAllele.Fertility.values()) {
					alleles.add(a.getAllele());
				}
				break;
			}
			case FLOWERING: {
				for (final ForestryAllele.Flowering a2 : ForestryAllele.Flowering.values()) {
					alleles.add(a2.getAllele());
				}
				break;
			}
			case HUMIDITY_TOLERANCE:
			case TEMPERATURE_TOLERANCE: {
				for (final Tolerance a3 : Tolerance.values()) {
					alleles.add(a3.getAllele());
				}
				break;
			}
			case LIFESPAN: {
				for (final ForestryAllele.Lifespan a4 : ForestryAllele.Lifespan.values()) {
					alleles.add(a4.getAllele());
				}
				break;
			}
			case SPEED: {
				for (final ForestryAllele.Speed a5 : ForestryAllele.Speed.values()) {
					alleles.add(a5.getAllele());
				}
				break;
			}
			case TERRITORY: {
				for (final ForestryAllele.Territory a6 : ForestryAllele.Territory.values()) {
					alleles.add(a6.getAllele());
				}
				break;
			}
			case NEVER_SLEEPS:
			case CAVE_DWELLING:
			case TOLERATES_RAIN: {
				for (final ForestryAllele.Bool a7 : ForestryAllele.Bool.values()) {
					alleles.add(a7.getAllele());
				}
				break;
			}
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
			positions.put(EnumBeeChromosome.SPECIES, new Point(28, 47));
			positions.put(EnumBeeChromosome.SPEED, new Point(28, 72));
			positions.put(EnumBeeChromosome.LIFESPAN, new Point(19, 20));
			positions.put(EnumBeeChromosome.FERTILITY, new Point(55, 65));
			positions.put(EnumBeeChromosome.TEMPERATURE_TOLERANCE, new Point(28, 1));
			positions.put(EnumBeeChromosome.NEVER_SLEEPS, new Point(61, 37));
			positions.put(EnumBeeChromosome.HUMIDITY_TOLERANCE, new Point(81, 76));
			positions.put(EnumBeeChromosome.TOLERATES_RAIN, new Point(44, 21));
			positions.put(EnumBeeChromosome.CAVE_DWELLING, new Point(3, 37));
			positions.put(EnumBeeChromosome.FLOWER_PROVIDER, new Point(4, 65));
			positions.put(EnumBeeChromosome.FLOWERING, new Point(83, 27));
			positions.put(EnumBeeChromosome.TERRITORY, new Point(71, 10));
			positions.put(EnumBeeChromosome.EFFECT, new Point(84, 54));
			return positions;
		}

		@Override
		public ITexture getTypeTexture() {
			return new StandardTexture(0, 0, 96, 96, ForestryCoreTexture.GUI_BREEDING);
		}
	}
}
