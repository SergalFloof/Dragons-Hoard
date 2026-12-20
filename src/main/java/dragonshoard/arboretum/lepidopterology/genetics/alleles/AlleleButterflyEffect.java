package dragonshoard.arboretum.lepidopterology.genetics.alleles;

import dragonshoard.arboretum.api.genetics.IEffectData;
import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflyEffect;
import dragonshoard.arboretum.api.lepidopterology.IEntityButterfly;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.alleles.AlleleCategorized;

public class AlleleButterflyEffect extends AlleleCategorized implements IAlleleButterflyEffect {

	protected AlleleButterflyEffect(String valueName, boolean isDominant) {
		super(Constants.MOD_ID, "bf", valueName, isDominant);
	}

	@Override
	public boolean isCombinable() {
		return true;
	}

	@Override
	public IEffectData validateStorage(IEffectData storedData) {
		return storedData;
	}

	@Override
	public IEffectData doEffect(IEntityButterfly butterfly, IEffectData storedData) {
		return storedData;
	}

}
