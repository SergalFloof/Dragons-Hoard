package dragonshoard.forestry.apiculture;

import dragonshoard.forestry.api.apiculture.DefaultBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeGenome;

public class AlvearyBeeModifier extends DefaultBeeModifier {
	@Override
	public float getTerritoryModifier(IBeeGenome genome, float currentModifier) {
		return 2.0f;
	}
}
