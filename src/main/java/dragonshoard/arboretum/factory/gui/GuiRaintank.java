
package dragonshoard.arboretum.factory.gui;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import dragonshoard.arboretum.core.gui.widgets.TankWidget;
import dragonshoard.arboretum.factory.tiles.TileRaintank;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiRaintank extends GuiForestryTitled<ContainerRaintank> {

    private final TileRaintank tile;

    public GuiRaintank(
            ContainerRaintank container,
            Inventory inventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/raintank.png",
                container,
                inventory,
                title,
                container.getTile()
        );

        this.tile = container.getTile();
        this.widgetManager.add(
                new TankWidget(this.widgetManager, 53, 17, 0)
        );
    }

    public GuiRaintank(
            int containerId,
            Inventory inventory,
            TileRaintank tile
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/raintank.png",
                new ContainerRaintank(containerId, inventory, tile),
                inventory,
                Component.empty(),
                tile
        );

        this.tile = tile;

        widgetManager.add(
                new TankWidget(widgetManager, 53, 17, 0)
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

        if (tile.isFilling()) {
            int progress = tile.getFillProgressScaled(24);

            graphics.blit(
                    textureFile,
                    leftPos + 80,
                    topPos + 39,
                    176,
                    74,
                    progress,
                    16
            );
        }
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addHintLedger("raintank");
    }
}
