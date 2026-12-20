package dragonshoard.arboretum.apiculture;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.DefaultBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;

public class BeehouseBeeModifier extends DefaultBeeModifier {
	@Override
	public float getProductionModifier(IBeeGenome genome, float currentModifier) {
		return 0.25f;
	}

	@Override
	public float getMutationModifier(IBeeGenome genome, IBeeGenome mate, float currentModifier) {
		return 0.0f;
	}

	@Override
	public float getLifespanModifier(IBeeGenome genome, @Nullable IBeeGenome mate, float currentModifier) {
		return 3.0f;
	}

	@Override
	public float getFloweringModifier(IBeeGenome genome, float currentModifier) {
		return 3.0f;
	}

	@Override
	public float getGeneticDecay(IBeeGenome genome, float currentModifier) {
		return 0.0f;
	}
}
