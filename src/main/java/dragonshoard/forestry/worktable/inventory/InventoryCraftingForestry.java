package dragonshoard.forestry.worktable.inventory;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;

import dragonshoard.forestry.core.gui.ContainerDummy;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.worktable.gui.ContainerWorktable;

public class InventoryCraftingForestry extends TransientCraftingContainer {

    public InventoryCraftingForestry(ContainerWorktable containerWorktable) {
        this((AbstractContainerMenu) containerWorktable, 3, 3);
    }

    public InventoryCraftingForestry() {
        this(ContainerDummy.INSTANCE, 3, 3);
    }

    private InventoryCraftingForestry(
            AbstractContainerMenu menu,
            int width,
            int height) {
        super(menu, width, height);
    }

    public InventoryCraftingForestry copy() {
        InventoryCraftingForestry copy =
                new InventoryCraftingForestry(ContainerDummy.INSTANCE, getWidth(), getHeight());

        for (int slot = 0; slot < getContainerSize(); slot++) {
            ItemStack stack = getItem(slot);
            copy.setItem(slot, stack.copy());
        }

        return copy;
    }
}