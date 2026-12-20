
package dragonshoard.arboretum.core.gui.elements;

import dragonshoard.arboretum.api.gui.IItemElement;
import net.minecraft.world.item.ItemStack;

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
