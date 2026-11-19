package dragonshoard.binnie.botany.api.genetics;

import dragonshoard.forestry.api.genetics.IMutation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;


public interface IFlowerMutation extends IMutation {
	@Override
	IFlowerRoot getRoot();

	float getChance(Level level, BlockPos pos, IAlleleFlowerSpecies allele0, IAlleleFlowerSpecies allele1, IFlowerGenome genome0, IFlowerGenome genome1);
}
