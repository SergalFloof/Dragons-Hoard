
package dragonshoard.arboretum.factory.gui;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import dragonshoard.arboretum.core.gui.widgets.TankWidget;
import dragonshoard.arboretum.factory.tiles.TileStill;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiStill extends GuiForestryTitled<ContainerStill> {

    private final TileStill tile;

    public GuiStill(
            ContainerStill container,
            Inventory inventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/still.png",
                container,
                inventory,
                title,
                container.getTile()
        );

        this.tile = container.getTile();
        this.widgetManager.add(
                new TankWidget(this.widgetManager, 35, 15, 0)
        );
        this.widgetManager.add(
                new TankWidget(this.widgetManager, 125, 15, 1)
        );
    }

    public GuiStill(
            int containerId,
            Inventory inventory,
            TileStill tile
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/still.png",
                new ContainerStill(containerId, inventory, tile),
                inventory,
                Component.empty(),
                tile
        );

        this.tile = tile;

        widgetManager.add(
                new TankWidget(widgetManager, 35, 15, 0)
        );

        widgetManager.add(
                new TankWidget(widgetManager, 125, 15, 1)
        );
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);

        // Static processing indicator
        graphics.blit(
                textureFile,
                leftPos + 81,
                topPos + 57,
                176,
                60,
                14,
                14
        );

        // Processing progress
        if (tile.getWorkCounter() > 0) {
            int progress = tile.getProgressScaled(16);

            graphics.blit(
                    textureFile,
                    leftPos + 84,
                    topPos + 17 + progress,
                    176,
                    74 + progress,
                    4,
                    17 - progress
            );
        }
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addHintLedger("still");
        addPowerLedger(tile.getEnergyManager());
    }
}
