
package dragonshoard.misc.tank.gui;

import dragonshoard.core.gui.GuiBC8;
import dragonshoard.core.gui.GuiIcon;
import dragonshoard.core.gui.pos.GuiRectangle;
import dragonshoard.misc.tank.container.ContainerTank;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GuiTank extends GuiBC8<ContainerTank> {

    private static final ResourceLocation TEXTURE_BASE =
            new ResourceLocation(
                    "dragons_hoard",
                    "textures/gui/tank.png"
            );

    private static final int SIZE_X = 176;
    private static final int SIZE_Y = 181;

    private static final GuiIcon ICON_GUI =
            new GuiIcon(
                    TEXTURE_BASE,
                    0,
                    0,
                    SIZE_X,
                    SIZE_Y
            );

    private static final GuiIcon ICON_TANK_OVERLAY =
            new GuiIcon(
                    TEXTURE_BASE,
                    176,
                    0,
                    16,
                    64
            );

    public GuiTank(
            ContainerTank container,
            Inventory playerInventory,
            Component title
    ) {
        super(container);

        xSize = SIZE_X;
        ySize = SIZE_Y;

        mainGui.shownElements.add(
                container.widgetTank.createGuiElement(
                        mainGui,
                        new GuiRectangle(
                                80,
                                18,
                                16,
                                64
                        ).offset(mainGui.rootElement),
                        ICON_TANK_OVERLAY
                )
        );
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTicks,
            int mouseX,
            int mouseY
    ) {
        mainGui.drawBackgroundLayer(
                graphics,
                partialTicks,
                mouseX,
                mouseY,
                () -> renderBackground(graphics)
        );

        ICON_GUI.drawScaledInside(
                graphics,
                mainGui.rootElement
        );

        mainGui.drawElementBackgrounds(graphics);
    }

    @Override
    protected void renderLabels(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        mainGui.preDrawForeground(graphics);

        Component title = Component.translatable(
                "tile.tankBlock.name"
        );

        int titleWidth = font.width(title);
        int titleX = (int) (
                mainGui.rootElement.getCenterX()
                        - titleWidth / 2.0D
        );

        int titleY = (int) (
                mainGui.rootElement.getY() + 6
        );

        graphics.drawString(
                font,
                title,
                titleX,
                titleY,
                0x404040,
                false
        );

        Component inventory = Component.translatable(
                "container.inventory"
        );

        graphics.drawString(
                font,
                inventory,
                (int) mainGui.rootElement.getX() + 8,
                (int) mainGui.rootElement.getY() + SIZE_Y - 96,
                0x404040,
                false
        );

        mainGui.drawElementForegrounds(
                graphics,
                () -> renderBackground(graphics)
        );

        drawForegroundLayerAboveElements();

        mainGui.postDrawForeground(graphics);
    }
}
