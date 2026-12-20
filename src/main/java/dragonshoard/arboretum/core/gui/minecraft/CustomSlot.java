package dragonshoard.arboretum.core.gui.minecraft;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.recipes.RecipeManagers;
import dragonshoard.arboretum.core.debug.SlotValidationDebug;
import dragonshoard.arboretum.core.items.ItemFruit;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.inventory.IInventorySlots;
import dragonshoard.arboretum.core.machines.inventory.InventorySlot;
import dragonshoard.arboretum.factory.recipes.FruitPressRecipeManager;

public class CustomSlot extends Slot {

    public CustomSlot(final Container inventory, final int index) {
        super(inventory, index, 0, 0);
    }

    @Override
    public boolean mayPlace(final ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        final InventorySlot inventorySlot = this.getInventorySlot();
        final String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        final boolean isLogTag = stack.is(ItemTags.LOGS);

        if (inventorySlot != null) {
            final boolean readOnly = inventorySlot.isReadOnly();
            final boolean validatorAccepts = inventorySlot.isValid(stack);
            final boolean accepted = !readOnly && validatorAccepts;

            if (!accepted) {
                final String validatorName = inventorySlot.getValidator() == null
                        ? "none"
                        : inventorySlot.getValidator().getClass().getName();

                SlotValidationDebug.logRejected(
                        "container=" + this.container.getClass().getName()
                                + ", guiSlotIndex=" + this.getSlotIndex()
                                + ", machineSlotIndex=" + inventorySlot.getIndex()
                                + ", slotName=" + inventorySlot.getName()
                                + ", item=" + itemId
                                + ", count=" + stack.getCount()
                                + ", itemHasMinecraftLogsTag=" + isLogTag
                                + ", readOnly=" + readOnly
                                + ", validator=" + validatorName
                                + ", validatorAccepts=" + validatorAccepts
                                + ", result=" + accepted
                                + (stack.getItem() instanceof ItemFruit
                                        ? ", fruitVariant=" + ItemFruit.getFruit(stack).getSerializedName()
                                                + ", fruitTag=" + stack.getTag()
                                                + ", fruitPressManager="
                                                + (RecipeManagers.fruitPressManager == null
                                                        ? "null"
                                                        : RecipeManagers.fruitPressManager.getClass().getName())
                                                + ", fruitPressRecipes="
                                                + FruitPressRecipeManager.describeRecipes()
                                        : "")
                );
            }

            return accepted;
        }

        final boolean containerAccepts =
                this.container.canPlaceItem(this.getSlotIndex(), stack);

        if (!containerAccepts) {
            SlotValidationDebug.logRejected(
                    "container=" + this.container.getClass().getName()
                            + ", guiSlotIndex=" + this.getSlotIndex()
                            + ", machineSlot=null"
                            + ", item=" + itemId
                            + ", count=" + stack.getCount()
                            + ", itemHasMinecraftLogsTag=" + isLogTag
                            + ", containerCanPlaceItem=" + containerAccepts
                            + ", result=false"
            );
        }

        return containerAccepts;
    }

    @Nullable
    public InventorySlot getInventorySlot() {
        // TileEntityMachine exposes IInventorySlots directly. Prefer that
        // direct interface before consulting the machine component registry.
        if (this.container instanceof IInventorySlots slots) {
            return slots.getSlot(this.getSlotIndex());
        }

        final IInventorySlots slots =
                Machine.getInterface(IInventorySlots.class, this.container);

        return slots == null ? null : slots.getSlot(this.getSlotIndex());
    }

    public boolean handleClick() {
        final InventorySlot slot = this.getInventorySlot();
        return slot != null && slot.isRecipe();
    }

    public void onSlotClick(
            final ContainerCraftGUI container,
            final int dragType,
            final ClickType clickType,
            final Player player
    ) {
        final ItemStack carried = player.containerMenu.getCarried();

        if (carried.isEmpty() || clickType == ClickType.PICKUP_ALL) {
            this.set(ItemStack.EMPTY);
        } else {
            final ItemStack oneItem = carried.copy();
            oneItem.setCount(1);
            this.set(oneItem);
        }

        this.setChanged();
    }
}
