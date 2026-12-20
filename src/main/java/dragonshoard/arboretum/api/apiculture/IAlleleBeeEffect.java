package dragonshoard.arboretum.api.apiculture;

import dragonshoard.arboretum.api.genetics.IAlleleEffect;
import dragonshoard.arboretum.api.genetics.IEffectData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IAlleleBeeEffect extends IAlleleEffect {

	/**
	 * Called by apiaries to cause an effect in the world. (server)
	 *
	 * @param genome     Genome of the bee queen causing this effect
	 * @param storedData Object containing the stored effect data for the apiary/hive the bee is in.
	 * @param housing    {@link IBeeHousing} the bee currently resides in.
	 * @return storedData, may have been manipulated.
	 */
	IEffectData doEffect(IBeeGenome genome, IEffectData storedData, IBeeHousing housing);

	/**
	 * Is called to produce visual bee effects. (client)
	 *
	 * @param genome     Genome of the bee queen causing this effect
	 * @param storedData Object containing the stored effect data for the apiary/hive the bee is in.
	 * @param housing    {@link IBeeHousing} the bee currently resides in.
	 * @return storedData, may have been manipulated.
	 */
	@OnlyIn(Dist.CLIENT)
	IEffectData doFX(IBeeGenome genome, IEffectData storedData, IBeeHousing housing);

}
