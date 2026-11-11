
package dragonshoard.forestry.factory.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.GuiForestryTitled;
import dragonshoard.forestry.core.gui.widgets.TankWidget;
import dragonshoard.forestry.factory.tiles.TileBottler;

public class GuiBottler extends GuiForestryTitled<ContainerBottler> {

    private final TileBottler tile;

    public GuiBottler(
            ContainerBottler container,
            Inventory inventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/bottler.png",
                container,
                inventory,
                title,
                container.getTile()
        );

        this.tile = container.getTile();

        this.widgetManager.add(
                new TankWidget(this.widgetManager, 80, 14, 0)
        );
    }

    public GuiBottler(
            int containerId,
            Inventory inventory,
            TileBottler tile
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/bottler.png",
                new ContainerBottler(containerId, inventory, tile),
                inventory,
                Component.empty(),
                tile
        );

        this.tile = tile;

        this.widgetManager.add(
                new TankWidget(this.widgetManager, 80, 14, 0)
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

        int progressArrow = tile.getProgressScaled(22);

        if (progressArrow > 0) {
            if (tile.isFillRecipe) {
                graphics.blit(
                        textureFile,
                        leftPos + 108,
                        topPos + 35,
                        177,
                        74,
                        progressArrow,
                        16
                );
            } else {
                graphics.blit(
                        textureFile,
                        leftPos + 46,
                        topPos + 35,
                        177,
                        74,
                        progressArrow,
                        16
                );
            }
        }
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addHintLedger("bottler");
        addPowerLedger(tile.getEnergyManager());
    }
}
