
package dragonshoard.arboretum.factory.gui;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import dragonshoard.arboretum.core.gui.widgets.TankWidget;
import dragonshoard.arboretum.factory.tiles.TileFermenter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiFermenter extends GuiForestryTitled<ContainerFermenter> {

    private final TileFermenter tile;

    public GuiFermenter(
            ContainerFermenter container,
            Inventory inventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/fermenter.png",
                container,
                inventory,
                title,
                container.getTile()
        );

        this.tile = container.getTile();
        this.widgetManager.add(
                new TankWidget(this.widgetManager, 35, 19, 0)
        );
        this.widgetManager.add(
                new TankWidget(this.widgetManager, 125, 19, 1)
        );
    }

    public GuiFermenter(
            int containerId,
            Inventory inventory,
            TileFermenter tile
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/fermenter.png",
                new ContainerFermenter(containerId, inventory, tile),
                inventory,
                Component.empty(),
                tile
        );

        this.tile = tile;

        widgetManager.add(
                new TankWidget(widgetManager, 35, 19, 0)
        );

        widgetManager.add(
                new TankWidget(widgetManager, 125, 19, 1)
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

        // Fuel remaining
        int fuelRemain = tile.getBurnTimeRemainingScaled(16);

        if (fuelRemain > 0) {
            graphics.blit(
                    textureFile,
                    leftPos + 98,
                    topPos + 46 + 17 - fuelRemain,
                    176,
                    78 + 17 - fuelRemain,
                    4,
                    fuelRemain
            );
        }

        // Raw bio mush remaining
        int bioRemain = tile.getFermentationProgressScaled(16);

        if (bioRemain > 0) {
            graphics.blit(
                    textureFile,
                    leftPos + 74,
                    topPos + 32 + 17 - bioRemain,
                    176,
                    60 + 17 - bioRemain,
                    4,
                    bioRemain
            );
        }
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addHintLedger("fermenter");
        addPowerLedger(tile.getEnergyManager());
    }
}
