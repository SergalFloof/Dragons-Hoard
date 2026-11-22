package dragonshoard.forestry.core.gui.controls.core;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.core.gui.IWidget;

public interface IControlValue<T> extends IWidget {
	@Nullable
	T getValue();

	void setValue(@Nullable final T value);
}
