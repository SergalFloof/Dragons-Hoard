package dragonshoard.forestry.factory.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.GuiForestryTitled;
import dragonshoard.forestry.core.gui.widgets.TankWidget;
import dragonshoard.forestry.factory.tiles.TileCarpenter;

public class GuiCarpenter extends GuiForestryTitled<ContainerCarpenter> {

    private final TileCarpenter tile;

    public GuiCarpenter(
            ContainerCarpenter container,
            Inventory inventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/carpenter.png",
                container,
                inventory,
                title,
                container.getTile()
        );

        this.tile = container.getTile();
        this.imageHeight = 218;

        this.widgetManager.add(
                new TankWidget(this.widgetManager, 150, 17, 0)
        );
    }

    public GuiCarpenter(
            int containerId,
            Inventory inventory,
            TileCarpenter tile
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/carpenter.png",
                new ContainerCarpenter(containerId, inventory, tile),
                inventory,
                Component.empty(),
                tile
        );

        this.tile = tile;
        this.imageHeight = 218;

        this.widgetManager.add(
                new TankWidget(this.widgetManager, 150, 17, 0)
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

        int progressScaled = tile.getProgressScaled(16);

        graphics.blit(
                textureFile,
                leftPos + 98,
                topPos + 51 + 16 - progressScaled,
                176,
                60 + 16 - progressScaled,
                4,
                progressScaled
        );
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addPowerLedger(tile.getEnergyManager());
        addHintLedger("carpenter");
    }
}