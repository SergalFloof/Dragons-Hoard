package forestry.apiculture;

import forestry.api.apiculture.DefaultBeeModifier;
import forestry.api.apiculture.IBeeGenome;

public class AlvearyBeeModifier extends DefaultBeeModifier {
	@Override
	public float getTerritoryModifier(IBeeGenome genome, float currentModifier) {
		return 2.0f;
	}
}
