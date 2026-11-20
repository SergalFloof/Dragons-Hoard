package dragonshoard.forestry.api.core.genetics;

import dragonshoard.forestry.api.core.INbtReadable;
import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;

import net.minecraft.nbt.CompoundTag;

public interface IGene extends INbtReadable, INbtWritable {

    IChromosomeType getChromosome();

    String getName();

    ISpeciesRoot getSpeciesRoot();

    IAllele getAllele();

    CompoundTag getNBTTagCompound();
}