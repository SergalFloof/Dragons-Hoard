
package dragonshoard.misc.chunkloader.client;

import dragonshoard.misc.chunkloader.menu.ChunkLoaderMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ChunkLoaderScreen extends AbstractContainerScreen<ChunkLoaderMenu> {

    private Button shapeButton;

    public ChunkLoaderScreen(
            ChunkLoaderMenu menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, title);

        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = 72;
    }

    @Override
    protected void init() {
        super.init();

        addRenderableWidget(Button.builder(
                Component.literal("-"),
                button -> minecraft.gameMode.handleInventoryButtonClick(
                        menu.containerId,
                        ChunkLoaderMenu.BUTTON_RADIUS_DOWN
                )
        ).bounds(leftPos + 28, topPos + 55, 20, 18).build());

        addRenderableWidget(Button.builder(
                Component.literal("+"),
                button -> minecraft.gameMode.handleInventoryButtonClick(
                        menu.containerId,
                        ChunkLoaderMenu.BUTTON_RADIUS_UP
                )
        ).bounds(leftPos + 55, topPos + 55, 20, 18).build());

        shapeButton = addRenderableWidget(Button.builder(
                Component.translatable(menu.getShape().getTranslationKey()),
                button -> minecraft.gameMode.handleInventoryButtonClick(
                        menu.containerId,
                        ChunkLoaderMenu.BUTTON_SHAPE_NEXT
                )
        ).bounds(leftPos + 95, topPos + 55, 68, 18).build());
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        shapeButton.setMessage(
                Component.translatable(menu.getShape().getTranslationKey())
        );

        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        int left = leftPos;
        int top = topPos;

        // Main panel
        graphics.fill(
                left,
                top,
                left + imageWidth,
                top + imageHeight,
                0xFFC6C6C6
        );

        // Outer border
        graphics.fill(left, top, left + imageWidth, top + 1, 0xFF404040);
        graphics.fill(left, top, left + 1, top + imageHeight, 0xFF404040);
        graphics.fill(left + imageWidth - 1, top,
                left + imageWidth, top + imageHeight, 0xFFFFFFFF);
        graphics.fill(left, top + imageHeight - 1,
                left + imageWidth, top + imageHeight, 0xFFFFFFFF);

        // Fuel slot area
        graphics.fill(
                left + 78,
                top + 33,
                left + 98,
                top + 53,
                0xFF555555);
                
             // Fuel progress bar background
                graphics.fill(
                        left + 104,
                        top + 35,
                        left + 164,
                        top + 53,
                        0xFF555555
                );

                // Fuel progress
                int fuelWidth = menu.getScaledFuelTime(56);

                if (fuelWidth > 0) {
                    graphics.fill(
                            left + 106,
                            top + 37,
                            left + 106 + fuelWidth,
                            top + 51,
                            0xFF55AA55
                    );
                }
        
    }

    @Override
    protected void renderLabels(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        graphics.drawString(
                font,
                title,
                titleLabelX,
                titleLabelY,
                0x404040,
                false
        );

        graphics.drawString(
                font,
                Component.translatable("container.inventory"),
                inventoryLabelX,
                inventoryLabelY,
                0x404040,
                false
        );

        graphics.drawString(
                font,
                Component.translatable(
                        "container.dragons_hoard.chunk_loader.fuel"
                ),
                80,
                20,
                0x404040,
                false
        );

        graphics.drawString(
                font,
                Component.translatable(
                        "container.dragons_hoard.chunk_loader.radius"
                ),
                8,
                60,
                0x404040,
                false
        );

        graphics.drawString(
                font,
                Integer.toString(menu.getRadius()),
                80,
                60,
                0x404040,
                false
        );
    }
}
