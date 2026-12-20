
package dragonshoard.arboretum.core.gui;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.widgets.TankWidget;
import dragonshoard.arboretum.core.render.EnumTankLevel;
import dragonshoard.arboretum.core.tiles.TileAnalyzer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiAnalyzer extends GuiForestryTitled<ContainerAnalyzer> {

    private final TileAnalyzer tile;

    public GuiAnalyzer(Inventory inventory, TileAnalyzer tile) {
        this(
                new ContainerAnalyzer(0, inventory, tile),
                inventory,
                Component.translatable(tile.getBlockState().getBlock().getDescriptionId())
        );
    }

    public GuiAnalyzer(
            ContainerAnalyzer menu,
            Inventory inventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/alyzer.png",
                menu,
                inventory,
                title,
                menu.getTile()
        );

        this.tile = menu.getTile();
        this.imageHeight = 176;

        // This screen draws its own machine title. Hide the generic
        // container title and player-inventory label.
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;

        this.widgetManager.add(
                new TankWidget(this.widgetManager, 95, 24, 0)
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

        int progress = tile.getProgressScaled(46);
        EnumTankLevel rated = EnumTankLevel.rateTankLevel(
                tile.getProgressScaled(100)
        );

        drawAnalyzeMeter(
                graphics,
                leftPos + 64,
                topPos + 30,
                progress,
                rated
        );
    }

    private void drawAnalyzeMeter(
            GuiGraphics graphics,
            int x,
            int y,
            int height,
            EnumTankLevel rated
    ) {
        int textureU = 176 + rated.getLevelScaled(16);
        int textureV = 60;

        graphics.blit(
                textureFile,
                x,
                y + 46 - height,
                textureU,
                textureV + 46 - height,
                4,
                height
        );
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addHintLedger("analyzer");
    }
}
