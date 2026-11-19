package dragonshoard.binnie.core.machines.inventory;

import dragonshoard.binnie.core.util.IValidator;

public abstract class Validator<T> implements IValidator<T> {
	public abstract String getTooltip();
}
