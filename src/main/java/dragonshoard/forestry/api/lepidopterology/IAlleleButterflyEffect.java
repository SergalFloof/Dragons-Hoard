package dragonshoard.forestry.api.lepidopterology;

import dragonshoard.forestry.api.genetics.IAlleleEffect;
import dragonshoard.forestry.api.genetics.IEffectData;

public interface IAlleleButterflyEffect extends IAlleleEffect {

	/**
	 * Used by butterflies to trigger effects in the world.
	 *
	 * @param butterfly {@link IEntityButterfly}
	 * @return {@link dragonshoard.forestry.api.genetics.IEffectData} for the next cycle.
	 */
	IEffectData doEffect(IEntityButterfly butterfly, IEffectData storedData);

}
