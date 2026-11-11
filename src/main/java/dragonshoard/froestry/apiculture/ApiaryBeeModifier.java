package forestry.apiculture;

import forestry.api.apiculture.DefaultBeeModifier;
import forestry.api.apiculture.IBeeGenome;

public class ApiaryBeeModifier extends DefaultBeeModifier {
	@Override
	public float getProductionModifier(IBeeGenome genome, float currentModifier) {
		return 0.1f;
	}
}
