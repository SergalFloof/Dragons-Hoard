package dragonshoard.arboretum.farming.gui;

import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import dragonshoard.arboretum.core.gui.widgets.SocketWidget;
import dragonshoard.arboretum.core.gui.widgets.TankWidget;
import dragonshoard.arboretum.farming.multiblock.IFarmControllerInternal;
import dragonshoard.arboretum.farming.tiles.TileFarm;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiFarm extends GuiForestryTitled<ContainerFarm> {

    private final TileFarm tile;

    public GuiFarm(
            ContainerFarm menu,
            Inventory playerInventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/mfarm.png",
                menu,
                playerInventory,
                title,
                menu.getFarmTile()
        );

        this.tile = menu.getFarmTile();

        // This screen draws its own translated title. Hide the generic
        // container title and player-inventory label from the base screen.
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;

        widgetManager.add(
                new TankWidget(widgetManager, 15, 19, 0)
                        .setOverlayOrigin(216, 18)
        );

        widgetManager.add(
                new SocketWidget(widgetManager, 69, 40, tile, 0)
        );

        IFarmControllerInternal farmController =
                tile.getMultiblockLogic().getController();

        widgetManager.add(new FarmLogicSlot(
                farmController, widgetManager, 69, 22, FarmDirection.NORTH
        ));
        widgetManager.add(new FarmLogicSlot(
                farmController, widgetManager, 69, 58, FarmDirection.SOUTH
        ));
        widgetManager.add(new FarmLogicSlot(
                farmController, widgetManager, 51, 40, FarmDirection.WEST
        ));
        widgetManager.add(new FarmLogicSlot(
                farmController, widgetManager, 87, 40, FarmDirection.EAST
        ));

        this.imageWidth = 216;
        this.imageHeight = 220;
    }

    @Override
    protected void addLedgers() {
        IFarmControllerInternal farmController =
                tile.getMultiblockLogic().getController();

        addErrorLedger(farmController);
        addClimateLedger(farmController);

        ledgerManager.add(new FarmLedger(
                ledgerManager,
                farmController.getFarmLedgerDelegate()
        ));

        addHintLedger("farm");
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);

        // Fertilizer remaining
        int fertilizerRemain = tile.getMultiblockLogic()
                .getController()
                .getStoredFertilizerScaled(16);

        if (fertilizerRemain > 0) {
            graphics.blit(
                    textureFile,
                    leftPos + 81,
                    topPos + 94 + 17 - fertilizerRemain,
                    216,
                    17 - fertilizerRemain,
                    4,
                    fertilizerRemain
            );
        }
    }
}
