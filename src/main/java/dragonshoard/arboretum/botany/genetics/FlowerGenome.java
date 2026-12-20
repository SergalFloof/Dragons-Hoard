package dragonshoard.arboretum.botany.genetics;


import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.botany.BotanyAPI;
import dragonshoard.arboretum.api.botany.gardening.EnumAcidity;
import dragonshoard.arboretum.api.botany.gardening.EnumMoisture;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerChromosome;
import dragonshoard.arboretum.api.botany.genetics.IAlleleFlowerSpecies;
import dragonshoard.arboretum.api.botany.genetics.IFlowerGenome;
import dragonshoard.arboretum.api.botany.genetics.IFlowerType;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.genetics.EnumTolerance;
import dragonshoard.arboretum.api.genetics.IAlleleFloat;
import dragonshoard.arboretum.api.genetics.IAlleleInteger;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IAlleleTolerance;
import dragonshoard.arboretum.api.genetics.IChromosome;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.botany.core.BotanyCore;
import dragonshoard.arboretum.core.genetics.Genome;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;

public class FlowerGenome extends Genome implements IFlowerGenome {
	public FlowerGenome(CompoundTag nbttagcompound) {
		super(nbttagcompound);
	}

	public FlowerGenome(IChromosome[] chromosomes) {
		super(chromosomes);
	}

	@Nullable
	public static IAlleleFlowerSpecies getSpecies(ItemStack itemStack) {
		if (!BotanyAPI.flowerRoot.isMember(itemStack)) {
			return null;
		}

		IAlleleSpecies species = getSpeciesDirectly(BotanyAPI.flowerRoot, itemStack);
		if (species instanceof IAlleleFlowerSpecies) {
			return (IAlleleFlowerSpecies) species;
		}
		return (IAlleleFlowerSpecies) getActiveAllele(itemStack, EnumFlowerChromosome.SPECIES, BotanyAPI.flowerRoot);
	}

	@Override
	public IAlleleFlowerSpecies getPrimary() {
		return (IAlleleFlowerSpecies) getChromosomes()[EnumFlowerChromosome.SPECIES.ordinal()].getPrimaryAllele();
	}

	@Override
	public IAlleleFlowerSpecies getSecondary() {
		return (IAlleleFlowerSpecies) getChromosomes()[EnumFlowerChromosome.SPECIES.ordinal()].getSecondaryAllele();
	}

	@Override
	public ISpeciesRoot getSpeciesRoot() {
		return BotanyCore.getFlowerRoot();
	}

	@Override
	public AlleleFlowerColor getPrimaryColor() {
		return ((AlleleFlowerColor) getActiveAllele(EnumFlowerChromosome.PRIMARY));
	}

	@Override
	public AlleleFlowerColor getSecondaryColor() {
		return ((AlleleFlowerColor) getActiveAllele(EnumFlowerChromosome.SECONDARY));
	}

	@Override
	public AlleleFlowerColor getStemColor() {
		return ((AlleleFlowerColor) getActiveAllele(EnumFlowerChromosome.STEM));
	}

	@Override
	public int getFertility() {
		return ((IAlleleInteger) getActiveAllele(EnumFlowerChromosome.FERTILITY)).getValue();
	}

	@Override
	public int getLifespan() {
		return ((IAlleleInteger) getActiveAllele(EnumFlowerChromosome.LIFESPAN)).getValue() / 5;
	}

	@Override
	public IFlowerType getType() {
		return getPrimary().getType();
	}

	@Override
	public EnumTolerance getToleranceTemperature() {
		return ((IAlleleTolerance) getActiveAllele(EnumFlowerChromosome.TEMPERATURE_TOLERANCE)).getValue();
	}

	@Override
	public EnumTolerance getToleranceMoisture() {
		return ((IAlleleTolerance) getActiveAllele(EnumFlowerChromosome.HUMIDITY_TOLERANCE)).getValue();
	}

	@Override
	public EnumTolerance getTolerancePH() {
		return ((IAlleleTolerance) getActiveAllele(EnumFlowerChromosome.PH_TOLERANCE)).getValue();
	}

	@Override
	public float getAgeChance() {
		return 1.0f * (float) Math.sqrt(2.0f / getLifespan());
	}

	@Override
	public float getSappiness() {
		return ((IAlleleFloat) getActiveAllele(EnumFlowerChromosome.SAPPINESS)).getValue();
	}

	@Override
	public boolean canTolerate(EnumAcidity acidity) {
		int pH = acidity.ordinal();
		int[] pHTol = ForestryManagerBase.getManager(ManagerGenetics.class).getTolerance(getTolerancePH());
		int fPH = getPrimary().getPH().ordinal();
		return pH >= fPH + pHTol[0] && pH <= fPH + pHTol[1];
	}

	@Override
	public boolean canTolerate(EnumMoisture moist) {
		int moisture = moist.ordinal();
		int[] moistTol = ForestryManagerBase.getManager(ManagerGenetics.class).getTolerance(getToleranceMoisture());
		int fMoisture = getPrimary().getMoisture().ordinal();
		return moisture >= fMoisture + moistTol[0] && moisture <= fMoisture + moistTol[1];
	}

	@Override
	public boolean canTolerate(EnumTemperature temperature) {
		int temp = temperature.ordinal();
		int[] tempTol = ForestryManagerBase.getManager(ManagerGenetics.class).getTolerance(getToleranceTemperature());
		int fTemp = getPrimary().getTemperature().ordinal();
		return temp >= fTemp + tempTol[0] && temp <= fTemp + tempTol[1];
	}
}
