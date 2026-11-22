package dragonshoard.forestry.core.machines.inventory;

import dragonshoard.forestry.core.utils.IValidator;

public abstract class Validator<T> implements IValidator<T> {
	public abstract String getTooltip();
}
