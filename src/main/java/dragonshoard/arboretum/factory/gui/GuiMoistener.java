
package dragonshoard.arboretum.factory.gui;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import dragonshoard.arboretum.core.gui.widgets.TankWidget;
import dragonshoard.arboretum.factory.tiles.TileMoistener;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiMoistener extends GuiForestryTitled<ContainerMoistener> {

    private final TileMoistener tile;

    public GuiMoistener(
            ContainerMoistener container,
            Inventory inventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/moistener.png",
                container,
                inventory,
                title,
                container.getTile()
        );

        this.tile = container.getTile();
        this.widgetManager.add(
                new TankWidget(this.widgetManager, 16, 16, 0)
        );
    }

    public GuiMoistener(
            int containerId,
            Inventory inventory,
            TileMoistener tile
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/moistener.png",
                new ContainerMoistener(containerId, inventory, tile),
                inventory,
                Component.empty(),
                tile
        );

        this.tile = tile;

        widgetManager.add(
                new TankWidget(widgetManager, 16, 16, 0)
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

        // Mycelium production progress
        if (tile.isProducing()) {
            int progress = tile.getProductionProgressScaled(16);

            graphics.blit(
                    textureFile,
                    leftPos + 124,
                    topPos + 36,
                    176,
                    74,
                    16 - progress,
                    16
            );
        }

        // Resource consumption progress
        if (tile.isWorking()) {
            int progress = tile.getConsumptionProgressScaled(54);

            graphics.blit(
                    textureFile,
                    leftPos + 93,
                    topPos + 18 + progress,
                    176,
                    92 + progress,
                    29,
                    54 - progress
            );
        }
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addHintLedger("moistener");
    }
}
