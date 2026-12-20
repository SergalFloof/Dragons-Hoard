
package dragonshoard.arboretum.factory.gui;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import dragonshoard.arboretum.core.gui.widgets.ReservoirWidget;
import dragonshoard.arboretum.factory.tiles.TileFabricator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiFabricator extends GuiForestryTitled<ContainerFabricator> {

    private final TileFabricator tile;

    public GuiFabricator(
            ContainerFabricator container,
            Inventory inventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/fabricator.png",
                container,
                inventory,
                title,
                container.getTile()
        );

        this.tile = container.getTile();
        this.imageHeight = 211;

        this.widgetManager.add(
                new ReservoirWidget(this.widgetManager, 26, 48, 0)
        );
    }

    public GuiFabricator(
            int containerId,
            Inventory inventory,
            TileFabricator tile
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/fabricator.png",
                new ContainerFabricator(containerId, inventory, tile),
                inventory,
                Component.empty(),
                tile
        );

        this.tile = tile;
        this.imageHeight = 211;

        widgetManager.add(
                new ReservoirWidget(widgetManager, 26, 48, 0)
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

        int heatScaled = tile.getHeatScaled(52);

        if (heatScaled > 0) {
            graphics.blit(
                    textureFile,
                    leftPos + 55,
                    topPos + 17 + 52 - heatScaled,
                    192,
                    52 - heatScaled,
                    4,
                    heatScaled
            );
        }

        int meltingPointScaled = tile.getMeltingPointScaled(52);

        if (meltingPointScaled > 0) {
            graphics.blit(
                    textureFile,
                    leftPos + 52,
                    topPos + 15 + 52 - meltingPointScaled,
                    196,
                    0,
                    10,
                    5
            );
        }
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addPowerLedger(tile.getEnergyManager());
        addHintLedger("fabricator");
    }
}
