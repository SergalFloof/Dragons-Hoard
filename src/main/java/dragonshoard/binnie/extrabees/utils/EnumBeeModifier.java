package dragonshoard.binnie.extrabees.utils;

import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.core.ModId;

public enum EnumBeeModifier {
	TERRITORY,
	MUTATION,
	LIFESPAN,
	PRODUCTION,
	FLOWERING,
	GENETIC_DECAY;

	public String getName() {
		return I18N.localise(ModId.EXTRA_BEES, "beemodifier." + this.name().toLowerCase());
	}
}
