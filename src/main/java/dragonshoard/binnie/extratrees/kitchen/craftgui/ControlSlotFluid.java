
package dragonshoard.binnie.extratrees.kitchen.craftgui;


import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.ITooltip;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.controls.ControlFluidDisplay;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.events.EventWidget;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.gui.resource.textures.CraftGUITexture;

import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

public class ControlSlotFluid extends Control implements ITooltip {

    protected final ControlFluidDisplay itemDisplay;

    @Nullable
    protected FluidStack fluidStack;

    public ControlSlotFluid(
            final IWidget parent,
            final int x,
            final int y,
            @Nullable final FluidStack fluid
    ) {
        this(parent, x, y, 18, fluid);
    }

    public ControlSlotFluid(
            final IWidget parent,
            final int x,
            final int y,
            final int size,
            @Nullable final FluidStack fluid
    ) {
        super(parent, x, y, size, size);

        this.addAttribute(Attribute.MOUSE_OVER);

        this.itemDisplay = new ControlFluidDisplay(this, 1, 1, size - 2);
        this.fluidStack = fluid;

        this.addSelfEventHandler(EventWidget.ChangeSize.class, event ->
                this.itemDisplay.setSize(this.getSize().sub(new Point(2, 2)))
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        CraftGUI.RENDER.texture(CraftGUITexture.SLOT, this.getArea());

        if (this.getTopParent().getMousedOverWidget() == this) {
            RenderUtil.drawGradientRect(
                    new Area(
                            new Point(1, 1),
                            this.getArea().size().sub(new Point(2, 2))
                    ),
                    -2130706433,
                    -2130706433
            );
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onUpdateClient() {
        super.onUpdateClient();
        this.itemDisplay.setFluidStack(this.getFluidStack());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(
            final Tooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
        final FluidStack fluid = this.getFluidStack();

        if (fluid == null || fluid.isEmpty()) {
            return;
        }

        tooltip.add(fluid.getDisplayName().getString());
    }

    @Nullable
    public FluidStack getFluidStack() {
        return this.fluidStack;
    }

    @Nullable
    @Override
    public Object getIngredient() {
        return this.getFluidStack();
    }

    @Override
    public boolean showBasicHelpTooltipsByDefault() {
        return this.getFluidStack() == null;
    }
}
