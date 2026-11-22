package dragonshoard.forestry.design.gui;

import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.design.Design;
import dragonshoard.forestry.design.api.IDesignerType;
import net.minecraft.item.ItemStack;

public class SlotValidatorDesignAdhesive extends SlotValidator {
	private final IDesignerType type;

	public SlotValidatorDesignAdhesive(final IDesignerType type) {
		super(Design.getSpritePolish());
		this.type = type;
	}

	@Override
	public boolean isValid(final ItemStack itemStack) {
		return this.type.getSystem().getAdhesive().isItemEqual(itemStack);
	}

	@Override
	public String getTooltip() {
		return this.type.getSystem().getAdhesive().getDisplayName();
	}
}
