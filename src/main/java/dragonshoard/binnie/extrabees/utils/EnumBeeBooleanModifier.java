package dragonshoard.binnie.extrabees.utils;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;

public enum EnumBeeBooleanModifier {
	SEALED,
	SELF_LIGHTED,
	SUNLIGHT_STIMULATED,
	HELLISH;

	public String getName() {
		return Translator.translateToLocalFormatted(Constants.EXTRA_BEES_MOD_ID + "beebooleanmodifier." + this.name().toLowerCase());
	}
}
