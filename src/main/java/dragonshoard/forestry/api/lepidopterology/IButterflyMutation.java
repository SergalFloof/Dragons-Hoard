package dragonshoard.forestry.api.lepidopterology;



import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IGenome;
import dragonshoard.forestry.api.genetics.IMutation;
import net.minecraft.world.level.Level;

public interface IButterflyMutation extends IMutation {
	float getChance(Level world, IButterflyNursery housing, IAllele allele0, IAllele allele1, IGenome genome0, IGenome genome1);
}
