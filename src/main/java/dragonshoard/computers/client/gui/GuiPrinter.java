package dragonshoard.computers.client.gui;

import dragonshoard.computers.shared.peripheral.printer.ContainerPrinter;
import dragonshoard.computers.shared.peripheral.printer.TilePrinter;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GuiPrinter extends AbstractContainerScreen<ContainerPrinter>
{
    private static final ResourceLocation BACKGROUND =
        new ResourceLocation("dragons_computers", "textures/gui/printer.png");

    private final TilePrinter printer;
    private final Component screenTitle;

    public GuiPrinter(
        ContainerPrinter menu,
        Inventory playerInventory,
        Component title
    )
    {
        super(menu, playerInventory, title);

        this.printer = menu.getPrinter();
        this.screenTitle = title;

        imageWidth = 176;
        imageHeight = 166;
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY)
    {
        Component inventoryTitle = Component.translatable("container.inventory");

        graphics.drawString(
            font,
            screenTitle,
            (imageWidth - font.width(screenTitle)) / 2,
            6,
            0x404040,
            false
        );

        graphics.drawString(
            font,
            inventoryTitle,
            8,
            imageHeight - 94,
            0x404040,
            false
        );
    }

    @Override
    protected void renderBg(
        GuiGraphics graphics,
        float partialTick,
        int mouseX,
        int mouseY
    )
    {
        int startX = (width - imageWidth) / 2;
        int startY = (height - imageHeight) / 2;

        // Draw the printer background.
        graphics.blit(
            BACKGROUND,
            startX,
            startY,
            0,
            0,
            imageWidth,
            imageHeight
        );

        // Draw the printing indicator.
        if (menu.isPrinting())
        {
            graphics.blit(
                BACKGROUND,
                startX + 34,
                startY + 21,
                176,
                0,
                25,
                45
            );
        }
    }
}