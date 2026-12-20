
package dragonshoard.arboretum.factory.gui;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import dragonshoard.arboretum.core.gui.widgets.SocketWidget;
import dragonshoard.arboretum.factory.tiles.TileCentrifuge;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiCentrifuge extends GuiForestryTitled<ContainerCentrifuge> {

    private final TileCentrifuge tile;

    public GuiCentrifuge(
            ContainerCentrifuge container,
            Inventory inventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/centrifugesocket2.png",
                container,
                inventory,
                title,
                container.getTile()
        );

        this.tile = container.getTile();
        this.widgetManager.add(
                new SocketWidget(this.widgetManager, 79, 37, this.tile, 0)
        );
    }

    public GuiCentrifuge(
            int containerId,
            Inventory inventory,
            TileCentrifuge tile
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/centrifugesocket2.png",
                new ContainerCentrifuge(containerId, inventory, tile),
                inventory,
                Component.empty(),
                tile
        );

        this.tile = tile;

        widgetManager.add(
                new SocketWidget(widgetManager, 79, 37, tile, 0)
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

        int progress = tile.getProgressScaled(16);

        if (progress > 0) {
            graphics.blit(
                    textureFile,
                    leftPos + 43,
                    topPos + 36 + 17 - progress,
                    176,
                    17 - progress,
                    4,
                    progress
            );

            graphics.blit(
                    textureFile,
                    leftPos + 67,
                    topPos + 36 + 17 - progress,
                    176,
                    17 - progress,
                    4,
                    progress
            );
        }
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addHintLedger("centrifuge");
        addPowerLedger(tile.getEnergyManager());
    }
}
