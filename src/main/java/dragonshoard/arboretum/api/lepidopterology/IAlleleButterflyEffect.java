package dragonshoard.arboretum.api.lepidopterology;

import dragonshoard.arboretum.api.genetics.IAlleleEffect;
import dragonshoard.arboretum.api.genetics.IEffectData;

public interface IAlleleButterflyEffect extends IAlleleEffect {

	/**
	 * Used by butterflies to trigger effects in the world.
	 *
	 * @param butterfly {@link IEntityButterfly}
	 * @return {@link dragonshoard.arboretum.api.genetics.IEffectData} for the next cycle.
	 */
	IEffectData doEffect(IEntityButterfly butterfly, IEffectData storedData);

}
