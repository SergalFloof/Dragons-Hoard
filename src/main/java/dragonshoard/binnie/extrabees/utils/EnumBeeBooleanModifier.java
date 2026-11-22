package dragonshoard.binnie.extrabees.utils;

import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.core.ModId;

public enum EnumBeeBooleanModifier {
	SEALED,
	SELF_LIGHTED,
	SUNLIGHT_STIMULATED,
	HELLISH;

	public String getName() {
		return Translator.translateToLocal(ModId.EXTRA_BEES, "beebooleanmodifier." + this.name().toLowerCase());
	}
}
