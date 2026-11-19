package dragonshoard.binnie.extrabees.utils;

import dragonshoard.binnie.core.ModId;
import dragonshoard.binnie.core.util.I18N;

public enum EnumBeeBooleanModifier {
	SEALED,
	SELF_LIGHTED,
	SUNLIGHT_STIMULATED,
	HELLISH;

	public String getName() {
		return I18N.localise(ModId.EXTRA_BEES, "beebooleanmodifier." + this.name().toLowerCase());
	}
}
