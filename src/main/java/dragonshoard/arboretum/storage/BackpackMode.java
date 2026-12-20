package dragonshoard.arboretum.storage;

import javax.annotation.Nullable;

public enum BackpackMode {
	NORMAL(null),
	LOCKED("for.storage.backpack.mode.locked"),
	RECEIVE("for.storage.backpack.mode.receiving"),
	RESUPPLY("for.storage.backpack.mode.resupply");

	@Nullable
	private final String unlocalizedInfo;

	BackpackMode(@Nullable String unlocalizedInfo) {
		this.unlocalizedInfo = unlocalizedInfo;
	}

	@Nullable
	public String getUnlocalizedInfo() {
		return unlocalizedInfo;
	}
}
