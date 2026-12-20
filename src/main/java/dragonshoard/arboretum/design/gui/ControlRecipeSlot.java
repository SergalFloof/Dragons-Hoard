package dragonshoard.arboretum.design.gui;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.events.EventMouse;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlSlotBase;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.TileEntityMachine;
import dragonshoard.arboretum.core.machines.component.IComponentRecipe;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class ControlRecipeSlot extends ControlSlotBase {

    public ControlRecipeSlot(
            final IWidget parent,
            final int x,
            final int y
    ) {
        super(parent, x, y, 50);

        this.addSelfEventHandler(EventMouse.Down.class, event -> {
            final Object inventory = Window.get(
                    ControlRecipeSlot.this.getWidget()
            ).getInventory();

            if (!(inventory instanceof TileEntityMachine)) {
                return;
            }

            final CompoundTag nbt = new CompoundTag();

            Window.get(
                    ControlRecipeSlot.this.getWidget()
            ).sendClientAction("recipe", nbt);
        });

        this.setRotating();
    }

    @Override
    public ItemStack getItemStack() {
        final IComponentRecipe recipe = Machine.getInterface(
                IComponentRecipe.class,
                Window.get(this).getInventory()
        );

        if (recipe != null && recipe.isRecipe()) {
            return recipe.getProduct();
        }

        return ItemStack.EMPTY;
    }
}