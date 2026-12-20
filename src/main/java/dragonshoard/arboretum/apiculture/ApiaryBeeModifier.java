package dragonshoard.arboretum.apiculture;

import dragonshoard.arboretum.api.apiculture.DefaultBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;

public class ApiaryBeeModifier extends DefaultBeeModifier {
	@Override
	public float getProductionModifier(IBeeGenome genome, float currentModifier) {
		return 0.1f;
	}
}
