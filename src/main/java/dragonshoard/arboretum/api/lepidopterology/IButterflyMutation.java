package dragonshoard.arboretum.api.lepidopterology;



import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IMutation;
import net.minecraft.world.level.Level;

public interface IButterflyMutation extends IMutation {
	float getChance(Level world, IButterflyNursery housing, IAllele allele0, IAllele allele1, IGenome genome0, IGenome genome1);
}
