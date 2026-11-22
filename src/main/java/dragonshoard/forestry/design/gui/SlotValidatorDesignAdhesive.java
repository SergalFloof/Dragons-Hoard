package dragonshoard.forestry.design.gui;

import dragonshoard.forestry.api.design.IDesignerType;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.design.Design;

import net.minecraft.world.item.ItemStack;

public class SlotValidatorDesignAdhesive extends SlotValidator {

    private final IDesignerType type;

    public SlotValidatorDesignAdhesive(final IDesignerType type) {
        super(Design.getSpritePolish());
        this.type = type;
    }

    @Override
    public boolean isValid(final ItemStack itemStack) {
        final ItemStack adhesive = this.type.getSystem().getAdhesive();

        return ItemStack.isSameItem(itemStack, adhesive)
                && itemStack.getDamageValue() == adhesive.getDamageValue();
    }

    @Override
    public String getTooltip() {
        return this.type.getSystem()
                .getAdhesive()
                .getHoverName()
                .getString();
    }
}