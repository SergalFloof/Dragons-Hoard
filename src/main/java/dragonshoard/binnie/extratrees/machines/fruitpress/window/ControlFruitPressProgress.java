
package dragonshoard.binnie.extratrees.machines.fruitpress.window;


import dragonshoard.binnie.extratrees.core.ExtraTreeTexture;
import dragonshoard.binnie.extratrees.machines.fruitpress.FruitPressMachine;
import dragonshoard.binnie.extratrees.machines.fruitpress.recipes.FruitPressRecipeManager;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.events.EventMouse;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.minecraft.ContainerCraftGUI;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlProgressBase;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.gui.resource.textures.StandardTexture;
import dragonshoard.forestry.core.gui.resource.textures.Texture;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.client.gui.GuiGraphics;

import net.minecraftforge.fluids.FluidStack;

public class ControlFruitPressProgress extends ControlProgressBase {

    private static final Texture PRESS_TEXTURE =
            new StandardTexture(
                    6, 0, 24, 52, ExtraTreeTexture.GUI
            );

    private static final Texture PRESS_SLOT =
            new StandardTexture(
                    9, 52, 34, 17, ExtraTreeTexture.GUI
            );

    protected ControlFruitPressProgress(
            final IWidget parent,
            final int x,
            final int y
    ) {
        super(parent, x, y, 37, 69);

        this.addAttribute(Attribute.MOUSE_OVER);

        this.addSelfEventHandler(EventMouse.Down.class, event -> {
            if (event.getY()
                    - event.getOrigin().getAbsolutePosition().yPos()
                    > 52 + Math.round(16 * this.progress)) {

                final CompoundTag action = new CompoundTag();

                Window.get(this.getWidget()).sendClientAction(
                        "clear-fruit",
                        action
                );
            } else {
                final CompoundTag action = new CompoundTag();

                Window.get(this.getWidget()).sendClientAction(
                        "fruitpress-click",
                        action
                );
            }
        });
    }

    @Override
    public void onRenderBackground(
            final int guiWidth,
            final int guiHeight
    ) {
        CraftGUI.RENDER.texture(
                PRESS_SLOT,
                new Point(3, 52)
        );

        final ContainerCraftGUI container =
                Window.get(this).getContainer();

        final Container inventory =
                Window.get(this).getInventory();

        Slot slotFromInventory = null;

        for (final Slot slot : container.slots) {
            if (slot.container == inventory
                    && slot.getSlotIndex() == FruitPressMachine.SLOT_CURRENT) {
                slotFromInventory = slot;
                break;
            }
        }

        if (slotFromInventory == null) {
            return;
        }

        final ItemStack input = slotFromInventory.getItem();

        if (input.isEmpty()) {
            return;
        }

        final FluidStack fluid =
                FruitPressRecipeManager.getOutput(input);

        if (fluid == null) {
            return;
        }

        RenderUtil.drawFluid(new Point(4, 52), fluid);
        RenderUtil.drawItem(new Point(4, 52), input);
    }

    @Override
    public void onRenderForeground(
            final int guiWidth,
            final int guiHeight
    ) {
        CraftGUI.RENDER.texture(
                PRESS_TEXTURE,
                new Point(
                        0,
                        Math.round(16 * this.progress)
                )
        );

        final GuiGraphics graphics = RenderUtil.getGuiGraphics();

        if (graphics != null) {
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
