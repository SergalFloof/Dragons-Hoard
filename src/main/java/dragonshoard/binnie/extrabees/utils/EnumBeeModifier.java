package dragonshoard.binnie.extrabees.utils;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;

public enum EnumBeeModifier {
	TERRITORY,
	MUTATION,
	LIFESPAN,
	PRODUCTION,
	FLOWERING,
	GENETIC_DECAY;

	public String getName() {
		return Translator.translateToLocal(Constants.EXTRA_BEES_MOD_ID + "beemodifier." + this.name().toLowerCase());
	}
}
