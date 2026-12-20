
package dragonshoard.arboretum.factory.machines.distillery.window;


import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.api.core.gui.IPoint;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.events.EventMouse;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlProgressBase;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.textures.StandardTexture;
import dragonshoard.arboretum.core.gui.resource.textures.Texture;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.texture.ForestryTexture;
import dragonshoard.arboretum.factory.machines.distillery.DistilleryLogic;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;

import net.minecraftforge.fluids.FluidStack;

public class ControlDistilleryProgress extends ControlProgressBase {

    public static final Texture DISTILLERY_BASE =
            new StandardTexture(43, 0, 58, 66, ForestryTexture.GUI);

    public static final Texture DISTILLERY_OVERLAY =
            new StandardTexture(139, 0, 18, 66, ForestryTexture.GUI);

    public static final Texture LIQUID_FLOW =
            new StandardTexture(101, 0, 38, 66, ForestryTexture.GUI);

    public static final Texture OUTPUT =
            new StandardTexture(68, 66, 17, 7, ForestryTexture.GUI);

    protected ControlDistilleryProgress(
            final IWidget parent,
            final int x,
            final int y
    ) {
        super(parent, x, y, 58, 66);

        this.addSelfEventHandler(EventMouse.Down.class, event -> {
            if (event.getButton() != 0) {
                return;
            }

            int distillationLevel = -1;

            final IPoint mousePosition = this.getRelativeMousePosition();

            if (new Area(45, 8, 19, 11).contains(mousePosition)) {
                distillationLevel = 0;
            } else if (new Area(45, 23, 19, 11).contains(mousePosition)) {
                distillationLevel = 1;
            } else if (new Area(45, 38, 19, 11).contains(mousePosition)) {
                distillationLevel = 2;
            }

            if (distillationLevel >= 0) {
                final CompoundTag nbt = new CompoundTag();
                nbt.putByte("i", (byte) distillationLevel);

                Window.get(this.getWidget()).sendClientAction(
                        "still-level",
                        nbt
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
                DISTILLERY_BASE,
                Point.ZERO
        );

        CraftGUI.RENDER.texturePercentage(
                LIQUID_FLOW,
                new Area(18, 0, 38, 66),
                Alignment.LEFT,
                this.progress
        );

        final DistilleryLogic component = Machine.getInterface(
                DistilleryLogic.class,
                Window.get(this).getInventory()
        );

        FluidStack stack = null;

        if (component != null) {
            stack = component.getCurrentFluid();
        }

        if (stack != null && !stack.isEmpty()) {
            for (int y = 0; y < 4; ++y) {
                RenderUtil.drawFluid(
                        new Point(1, 1 + y * 16),
                        stack
                );
            }
        }
    }

    @Override
    public void onRenderForeground(
            final int guiWidth,
            final int guiHeight
    ) {
        final DistilleryLogic distilleryLogic = Machine.getInterface(
                DistilleryLogic.class,
                Window.get(this).getInventory()
        );

        if (distilleryLogic == null) {
            return;
        }

        final int level = distilleryLogic.getLevel();

        CraftGUI.RENDER.texture(
                OUTPUT,
                new Point(47, 14 + level * 15)
        );

        CraftGUI.RENDER.texture(
                DISTILLERY_OVERLAY,
                Point.ZERO
        );

        final GuiGraphics graphics = RenderUtil.getGuiGraphics();

        if (graphics != null) {
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
