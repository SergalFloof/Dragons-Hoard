package dragonshoard.misc.pipes.gui;

import com.mojang.blaze3d.systems.RenderSystem;

import dragonshoard.misc.pipes.container.ContainerFilteredBuffer_BC8;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GuiFilteredBuffer
        extends AbstractContainerScreen<ContainerFilteredBuffer_BC8> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(
                    "buildcrafttransport",
                    "textures/gui/filtered_buffer.png"
            );

    private static final int SIZE_X = 176;
    private static final int SIZE_Y = 169;

    public GuiFilteredBuffer(
            ContainerFilteredBuffer_BC8 menu,
            Inventory inventory,
            Component title
    ) {
        super(menu, inventory, title);

        imageWidth = SIZE_X;
        imageHeight = SIZE_Y;
        inventoryLabelY = imageHeight - 93;
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, TEXTURE);

        graphics.blit(
                TEXTURE,
                leftPos,
                topPos,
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
        Component title = Component.translatable(
                "tile.filteredBufferBlock.name"
        );

        graphics.drawString(
                font,
                title,
                (imageWidth - font.width(title)) / 2,
                10,
                0x404040,
                false
        );

        Component inventoryLabel = Component.translatable(
                "container.inventory"
        );

        graphics.drawString(
                font,
                inventoryLabel,
                8,
                inventoryLabelY,
                0x404040,
                false
        );
    }
}