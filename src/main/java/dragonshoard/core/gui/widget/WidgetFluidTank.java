
package dragonshoard.core.gui.widget;

import java.io.IOException;
import java.util.List;

import dragonshoard.core.client.render.fluid.FluidGuiRenderer;
import dragonshoard.core.fluid.Tank;
import dragonshoard.core.fluid.FluidSmoother;
import dragonshoard.misc.tank.debug.TankDebug;
import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.ContainerBC_Neptune;
import dragonshoard.core.gui.GuiElementSimple;
import dragonshoard.core.gui.GuiIcon;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.IInteractionElement;
import dragonshoard.core.gui.Widget_Neptune;
import dragonshoard.core.gui.elem.ToolTip;
import dragonshoard.core.gui.help.ElementHelpInfo;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.network.PacketBufferBC;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fluids.FluidStack;

public class WidgetFluidTank
        extends Widget_Neptune<ContainerBC_Neptune> {

    private static final byte NET_CLICK = 0;

    private final Tank tank;
    private final FluidSmoother smoother;

    public WidgetFluidTank(
            ContainerBC_Neptune container,
            Tank tank,
            FluidSmoother smoother
    ) {
        super(container);
        this.tank = tank;
        this.smoother = smoother;
    }

    @Override
    public void handleWidgetDataServer(
            NetworkEvent.Context context,
            PacketBufferBC buffer
    ) throws IOException {
        byte id = buffer.readByte();

        if (id == NET_CLICK) {
            onTankClicked(context);
        }
    }

    /**
     * Override this in a specialized tank widget when clicking
     * the tank should perform a machine-specific action.
     */
    protected void onTankClicked(NetworkEvent.Context context) {
    }

    @OnlyIn(Dist.CLIENT)
    public IGuiElement createGuiElement(
            BuildCraftGui gui,
            IGuiArea area,
            GuiIcon overlay
    ) {
        return new GuiElementFluidTank(gui, area, overlay);
    }

    @OnlyIn(Dist.CLIENT)
    private final class GuiElementFluidTank
            extends GuiElementSimple
            implements IInteractionElement {

        private final GuiIcon overlay;
        private String lastLoggedFluid = "";
        private int lastLoggedAmount = Integer.MIN_VALUE;

        private GuiElementFluidTank(
                BuildCraftGui gui,
                IGuiArea area,
                GuiIcon overlay
        ) {
            super(gui, area);
            this.overlay = overlay;
        }

        @Override
        public void drawBackground(
                GuiGraphics graphics,
                float partialTicks
        ) {
            FluidStack smoothedFluid = smoother.getFluidForRender();
            FluidStack fluid = smoothedFluid;

            if (fluid == null || fluid.isEmpty()) {
                fluid = tank.getFluid();
            }

            String fluidName = fluid.isEmpty()
                    ? "empty" : fluid.getFluid().toString();
            int amount = fluid.isEmpty() ? 0 : fluid.getAmount();
            if (!fluidName.equals(lastLoggedFluid)
                    || amount != lastLoggedAmount) {
                lastLoggedFluid = fluidName;
                lastLoggedAmount = amount;
                TankDebug.log("GUI render fluid state: fluid=" + fluidName
                        + ", amount=" + amount + "mB"
                        + ", tankStored=" + tank.getFluidAmount() + "mB"
                        + ", capacity=" + tank.getCapacity() + "mB"
                        + ", renderSource=" + (smoothedFluid == null
                                || smoothedFluid.isEmpty()
                                ? "local tank fallback" : "fluid smoother"));
            }

            if (!fluid.isEmpty() && tank.getCapacity() > 0) {
                double filledHeight = getHeight()
                        * Math.min(
                                1.0D,
                                (double) fluid.getAmount()
                                        / tank.getCapacity()
                        );

                FluidGuiRenderer.drawFluid(
                        graphics,
                        fluid,
                        getX(),
                        getY() + getHeight() - filledHeight,
                        getX() + getWidth(),
                        getY() + getHeight()
                );
            }

            if (overlay != null) {
                overlay.drawCutInside(graphics, this);
            }
        }

        @Override
        public void onMouseClicked(int button) {
            if (contains(gui.mouse)) {
                sendWidgetData(buffer ->
                        buffer.writeByte(NET_CLICK)
                );
            }
        }

        @Override
        public void addToolTips(List<ToolTip> tooltips) {
            if (!contains(gui.mouse)) {
                return;
            }

            // The client-side Tank instance is not the authoritative fluid
            // store. Use the amount received by FluidSmoother for the tooltip,
            // just as the gauge renderer does.
            FluidStack fluid = smoother.getFluidForRender();

            if (fluid == null || fluid.isEmpty()) {
                fluid = tank.getFluid();
            }

            String contents;

            if (fluid == null || fluid.isEmpty()) {
                contents = "0 / " + tank.getCapacity() + " mB";
            } else {
                contents = fluid.getFluid().getFluidType()
                        .getDescription(fluid).getString()
                        + " (" + fluid.getAmount()
                        + " / " + tank.getCapacity() + " mB)";
            }

            tooltips.add(new ToolTip(contents));
        }

        @Override
        public void addHelpElements(
                List<ElementHelpInfo.HelpPosition> elements
        ) {
            ElementHelpInfo help = new ElementHelpInfo(
                    tank.getTankName(),
                    0xFFFFFF,
                    Tank.DEFAULT_HELP_KEY
            );

            elements.add(help.target(expand(4.0D)));
        }
    }
}
