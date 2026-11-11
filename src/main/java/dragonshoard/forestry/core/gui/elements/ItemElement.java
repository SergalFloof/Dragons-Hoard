
package dragonshoard.forestry.core.gui.elements;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.gui.IItemElement;

public class ItemElement extends AbstractItemElement implements IItemElement {
    private ItemStack stack;

    public ItemElement(int xPos, int yPos, ItemStack stack) {
        super(xPos, yPos);
        this.stack = stack;
    }

    @Override
    public ItemStack getStack() {
        return stack;
    }

    @Override
    public IItemElement setStack(ItemStack stack) {
        this.stack = stack;
        return this;
    }
}
