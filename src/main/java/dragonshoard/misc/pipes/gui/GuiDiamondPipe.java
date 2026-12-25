package dragonshoard.misc.pipes.gui;

import dragonshoard.misc.pipes.container.ContainerDiamondPipe;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GuiDiamondPipe extends AbstractContainerScreen<ContainerDiamondPipe> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation("arboretum", "textures/gui/filter.png");

    public GuiDiamondPipe(
            ContainerDiamondPipe menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, title);

        this.imageWidth = 175;
        this.imageHeight = 225;
        this.inventoryLabelY = 128;
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        int x = leftPos;
        int y = topPos;

        graphics.blit(
                TEXTURE,
                x,
                y,
                0,
                0,
                imageWidth,
                imageHeight
        );
    }

    @Override
    protected void renderLabels(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        graphics.drawString(
                font,
                Component.translatable("gui.pipes.emerald.title"),
                8,
                6,
                0x404040,
                false
        );

        graphics.drawString(
                font,
                Component.translatable("container.inventory"),
                8,
                inventoryLabelY,
                0x404040,
                false
        );
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}