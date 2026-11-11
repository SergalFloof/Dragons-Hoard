package dragonshoard.forestry.api.arboriculture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.genetics.IAlleleEffect;
import dragonshoard.forestry.api.genetics.IEffectData;

/**
 * Simple allele encapsulating a leaf effect. (Not implemented)
 */
public interface IAlleleLeafEffect extends IAlleleEffect {

	IEffectData doEffect(ITreeGenome genome, IEffectData storedData, Level world, BlockPos pos);

}