package dragonshoard.arboretum.api.arboriculture;

import java.util.Locale;

public enum WoodBlockKind {
	LOG,
	PLANKS,
	SLAB,
	FENCE,
	FENCE_GATE,
	STAIRS,
	DOOR;

	public String getName() {
		return name().toLowerCase(Locale.ENGLISH);
	}

	@Override
	public String toString() {
		return getName();
	}
}