
package dragonshoard.arboretum.factory.gui;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import dragonshoard.arboretum.core.gui.widgets.SocketWidget;
import dragonshoard.arboretum.core.gui.widgets.TankWidget;
import dragonshoard.arboretum.factory.tiles.TileSqueezer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiSqueezer extends GuiForestryTitled<ContainerSqueezer> {

    private final TileSqueezer tile;

    public GuiSqueezer(
            ContainerSqueezer container,
            Inventory inventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/squeezersocket.png",
                container,
                inventory,
                title,
                container.getTile()
        );

        this.tile = container.getTile();
        this.widgetManager.add(
                new TankWidget(this.widgetManager, 122, 18, 0)
        );
        this.widgetManager.add(
                new SocketWidget(this.widgetManager, 75, 20, this.tile, 0)
        );
    }

    public GuiSqueezer(
            int containerId,
            Inventory inventory,
            TileSqueezer tile
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/squeezersocket.png",
                new ContainerSqueezer(containerId, inventory, tile),
                inventory,
                Component.empty(),
                tile
        );

        this.tile = tile;

        widgetManager.add(
                new TankWidget(widgetManager, 122, 18, 0)
        );

        widgetManager.add(
                new SocketWidget(widgetManager, 75, 20, tile, 0)
        );
    }

    @Override
    protected void drawWidgets(GuiGraphics graphics) {
        int progress = tile.getProgressScaled(43);

        graphics.blit(
                textureFile,
                75,
                41,
                176,
                60,
                progress,
                18
        );

        super.drawWidgets(graphics);
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addPowerLedger(tile.getEnergyManager());
        addHintLedger("squeezer");
    }
}
