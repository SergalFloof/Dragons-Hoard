
package dragonshoard.forestry.energy.gui;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;

import dragonshoard.forestry.core.gui.tooltips.ToolTip;
import dragonshoard.forestry.core.gui.widgets.ReservoirWidget;
import dragonshoard.forestry.core.gui.widgets.WidgetManager;
import dragonshoard.forestry.core.utils.Translator;

@OnlyIn(Dist.CLIENT)
public class BiogasSlot extends ReservoirWidget {

    public BiogasSlot(
            WidgetManager manager,
            int xPos,
            int yPos,
            int slot) {
        super(manager, xPos, yPos, slot);
    }

    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        ToolTip toolTip = new ToolTip();
        IFluidTank tank = getTank();

        if (tank != null) {
            FluidStack fluid = tank.getFluid();

            if (fluid.isEmpty()) {
                toolTip.add(Translator.translateToLocal("for.gui.empty"));
            } else {
                toolTip.add(fluid.getDisplayName().getString());
            }
        }

        return toolTip;
    }

    @Override
    public void handleMouseClick(
            int mouseX,
            int mouseY,
            int mouseButton) {
        // Pipette interaction is intentionally disabled for this slot.
    }
}
