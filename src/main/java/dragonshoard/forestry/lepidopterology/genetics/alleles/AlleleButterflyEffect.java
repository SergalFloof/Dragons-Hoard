package dragonshoard.forestry.lepidopterology.genetics.alleles;

import dragonshoard.forestry.api.genetics.IEffectData;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflyEffect;
import dragonshoard.forestry.api.lepidopterology.IEntityButterfly;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.genetics.alleles.AlleleCategorized;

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
