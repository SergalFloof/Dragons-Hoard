
package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.apiculture.multiblock.IAlvearyControllerInternal;
import dragonshoard.arboretum.apiculture.multiblock.TileAlveary;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import dragonshoard.arboretum.core.render.EnumTankLevel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiAlveary extends GuiForestryTitled<ContainerAlveary> {

    private final TileAlveary tile;

    public GuiAlveary(
            ContainerAlveary menu,
            Inventory inventory,
            Component title
    ) {
        this(menu, inventory, title, menu.getTile());
    }

    public GuiAlveary(
            ContainerAlveary menu,
            Inventory inventory,
            Component title,
            TileAlveary tile
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/alveary.png",
                menu,
                inventory,
                title,
                tile
        );

        this.tile = tile;
        this.inventoryLabelY = -1000;
        this.imageHeight = 190;
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY) {

        super.renderBg(graphics, partialTick, mouseX, mouseY);

        IAlvearyControllerInternal alvearyController =
                tile.getMultiblockLogic().getController();

        if (alvearyController == null) {
            return;
        }

        int health = alvearyController.getHealthScaled(46);
        EnumTankLevel rated = EnumTankLevel.rateTankLevel(
                alvearyController.getHealthScaled(100)
        );

        drawHealthMeter(graphics, leftPos + 20, topPos + 37, health, rated);
    }

    private void drawHealthMeter(
            GuiGraphics graphics,
            int x,
            int y,
            int height,
            EnumTankLevel rated) {

        int textureX = 176 + rated.getLevelScaled(16);
        int textureY = 46 - height;

        graphics.blit(
                textureFile,
                x,
                y + 46 - height,
                textureX,
                textureY,
                4,
                height
        );
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addClimateLedger(tile);
        addHintLedger("apiary");
        addOwnerLedger(tile);
    }
}
