package dragonshoard.binnie.extrabees.utils;

import dragonshoard.forestry.core.ModId;
import dragonshoard.forestry.core.utils.Translator;

public enum EnumBeeBooleanModifier {
	SEALED,
	SELF_LIGHTED,
	SUNLIGHT_STIMULATED,
	HELLISH;

	public String getName() {
		return Translator.translateToLocalFormatted(ModId.EXTRA_BEES + "beebooleanmodifier." + this.name().toLowerCase());
	}
}
