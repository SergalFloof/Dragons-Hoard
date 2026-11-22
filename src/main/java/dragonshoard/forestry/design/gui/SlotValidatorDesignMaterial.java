package dragonshoard.forestry.design.gui;

import dragonshoard.forestry.api.design.IDesignMaterial;
import dragonshoard.forestry.api.design.IDesignerType;
import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;

import net.minecraft.world.item.ItemStack;

public class SlotValidatorDesignMaterial extends SlotValidator {

    private final IDesignerType type;

    public SlotValidatorDesignMaterial(final IDesignerType type) {
        super(ManagerMachine.getSpriteBlock());
        this.type = type;
    }

    @Override
    public boolean isValid(final ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return false;
        }

        final IDesignMaterial material =
                this.type.getSystem().getMaterial(itemStack);

        return material != null;
    }

    @Override
    public String getTooltip() {
        return this.type.getMaterialTooltip();
    }
}