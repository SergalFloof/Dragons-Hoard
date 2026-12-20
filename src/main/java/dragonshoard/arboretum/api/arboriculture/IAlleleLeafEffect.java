package dragonshoard.arboretum.api.arboriculture;

import dragonshoard.arboretum.api.genetics.IAlleleEffect;
import dragonshoard.arboretum.api.genetics.IEffectData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Simple allele encapsulating a leaf effect. (Not implemented)
 */
public interface IAlleleLeafEffect extends IAlleleEffect {

	IEffectData doEffect(ITreeGenome genome, IEffectData storedData, Level world, BlockPos pos);

}