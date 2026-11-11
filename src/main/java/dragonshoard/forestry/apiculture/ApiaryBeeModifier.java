package dragonshoard.forestry.apiculture;

import dragonshoard.forestry.api.apiculture.DefaultBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeGenome;

public class ApiaryBeeModifier extends DefaultBeeModifier {
	@Override
	public float getProductionModifier(IBeeGenome genome, float currentModifier) {
		return 0.1f;
	}
}
