package dragonshoard.computers.client.gui;

import dragonshoard.computers.shared.peripheral.diskdrive.ContainerDiskDrive;
import dragonshoard.computers.shared.peripheral.diskdrive.TileDiskDrive;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GuiDiskDrive extends AbstractContainerScreen<ContainerDiskDrive>
{
    private static final ResourceLocation BACKGROUND =
        new ResourceLocation("dragons_computers", "textures/gui/diskdrive.png");

    private final TileDiskDrive diskDrive;
    private final Component screenTitle;

    public GuiDiskDrive(
        ContainerDiskDrive menu,
        Inventory playerInventory,
        Component title
    )
    {
        super(menu, playerInventory, title);

        this.diskDrive = menu.getDiskDrive();
        this.screenTitle = title;

        imageWidth = 176;
        imageHeight = 166;
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY)
    {
    	Component title = diskDrive.getBlockState().getBlock().getName();
        String inventoryTitle = Component.translatable("container.inventory").getString();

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
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        graphics.blit(
            BACKGROUND,
            x,
            y,
            0,
            0,
            imageWidth,
            imageHeight
        );
    }
}