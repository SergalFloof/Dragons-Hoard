package dragonshoard.binnie.extrabees.utils;

import dragonshoard.forestry.core.ModId;
import dragonshoard.forestry.core.utils.Translator;

public enum EnumBeeModifier {
	TERRITORY,
	MUTATION,
	LIFESPAN,
	PRODUCTION,
	FLOWERING,
	GENETIC_DECAY;

	public String getName() {
		return Translator.translateToLocal(ModId.EXTRA_BEES + "beemodifier." + this.name().toLowerCase());
	}
}
