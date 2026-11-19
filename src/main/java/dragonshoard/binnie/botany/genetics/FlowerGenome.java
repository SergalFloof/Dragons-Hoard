package dragonshoard.binnie.botany.genetics;

import dragonshoard.binnie.botany.api.BotanyAPI;
import dragonshoard.binnie.botany.api.gardening.EnumAcidity;
import dragonshoard.binnie.botany.api.gardening.EnumMoisture;
import dragonshoard.binnie.botany.api.genetics.EnumFlowerChromosome;
import dragonshoard.binnie.botany.api.genetics.IAlleleFlowerSpecies;
import dragonshoard.binnie.botany.api.genetics.IFlowerGenome;
import dragonshoard.binnie.botany.api.genetics.IFlowerType;
import dragonshoard.binnie.botany.core.BotanyCore;
import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.genetics.EnumTolerance;
import dragonshoard.forestry.api.genetics.IAlleleFloat;
import dragonshoard.forestry.api.genetics.IAlleleInteger;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IAlleleTolerance;
import dragonshoard.forestry.api.genetics.IChromosome;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.genetics.Genome;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import javax.annotation.Nullable;

public class FlowerGenome extends Genome implements IFlowerGenome {
	public FlowerGenome(NBTTagCompound nbttagcompound) {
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
		int[] pHTol = dragonshoard.binnie.GENETICS.getTolerance(getTolerancePH());
		int fPH = getPrimary().getPH().ordinal();
		return pH >= fPH + pHTol[0] && pH <= fPH + pHTol[1];
	}

	@Override
	public boolean canTolerate(EnumMoisture moist) {
		int moisture = moist.ordinal();
		int[] moistTol = dragonshoard.binnie.GENETICS.getTolerance(getToleranceMoisture());
		int fMoisture = getPrimary().getMoisture().ordinal();
		return moisture >= fMoisture + moistTol[0] && moisture <= fMoisture + moistTol[1];
	}

	@Override
	public boolean canTolerate(EnumTemperature temperature) {
		int temp = temperature.ordinal();
		int[] tempTol = dragonshoard.binnie.GENETICS.getTolerance(getToleranceTemperature());
		int fTemp = getPrimary().getTemperature().ordinal();
		return temp >= fTemp + tempTol[0] && temp <= fTemp + tempTol[1];
	}
}
