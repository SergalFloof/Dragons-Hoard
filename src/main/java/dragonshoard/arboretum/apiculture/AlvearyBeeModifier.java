package dragonshoard.arboretum.apiculture;

import dragonshoard.arboretum.api.apiculture.DefaultBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;

public class AlvearyBeeModifier extends DefaultBeeModifier {
	@Override
	public float getTerritoryModifier(IBeeGenome genome, float currentModifier) {
		return 2.0f;
	}
}
