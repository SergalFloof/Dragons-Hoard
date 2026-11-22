package dragonshoard.forestry.design.gui;

import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.design.api.IDesignMaterial;
import dragonshoard.forestry.design.api.IDesignerType;
import net.minecraft.item.ItemStack;

public class SlotValidatorDesignMaterial extends SlotValidator {
	private final IDesignerType type;

	public SlotValidatorDesignMaterial(final IDesignerType type) {
		super(ManagerMachine.getSpriteBlock());
		this.type = type;
	}

	@Override
	public boolean isValid(final ItemStack itemStack) {
		final IDesignMaterial mat = this.type.getSystem().getMaterial(itemStack);
		return !itemStack.isEmpty() && mat != null;
	}

	@Override
	public String getTooltip() {
		return this.type.getMaterialTooltip();
	}
}
