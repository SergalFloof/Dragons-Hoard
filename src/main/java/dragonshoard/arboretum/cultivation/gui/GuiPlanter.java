
package dragonshoard.arboretum.cultivation.gui;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.core.ModuleCore;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import dragonshoard.arboretum.core.gui.widgets.TankWidget;
import dragonshoard.arboretum.cultivation.gui.widgets.GhostItemStackWidget;
import dragonshoard.arboretum.cultivation.inventory.InventoryPlanter;
import dragonshoard.arboretum.cultivation.tiles.TilePlanter;
import dragonshoard.arboretum.farming.gui.FarmLedger;
import net.minecraft.client.gui.GuiGraphics;

public class GuiPlanter extends GuiForestryTitled<ContainerPlanter> {

    private final TilePlanter tile;

    public GuiPlanter(
            int containerId,
            TilePlanter tile,
            Inventory playerInventory) {

        super(
                Constants.TEXTURE_PATH_GUI + "/planter.png",
                new ContainerPlanter(containerId, playerInventory.player, tile),
                playerInventory,
                net.minecraft.network.chat.Component.empty(),
                tile
        );

        this.tile = tile;

        this.imageWidth = 202;
        this.imageHeight = 192;

        NonNullList<ItemStack> resourceStacks = tile.createResourceStacks();
        NonNullList<ItemStack> germlingStacks = tile.createGermlingStacks();
        NonNullList<ItemStack> productionStacks = tile.createProductionStacks();

        widgetManager.add(
                new TankWidget(widgetManager, 178, 44, 0)
                        .setOverlayOrigin(imageWidth, 18)
        );

        // Resources
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                int index = j + i * 2;

                if (resourceStacks.size() == 4) {
                    widgetManager.add(new GhostItemStackWidget(
                            widgetManager,
                            11 + j * 18,
                            65 + i * 18,
                            resourceStacks.get(index),
                            menu.slots.get(
                                    36 + InventoryPlanter.SLOT_RESOURCES_1 + index
                            )
                    ));
                }
            }
        }

        // Germlings
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                int index = j + i * 2;

                if (germlingStacks.size() == 4) {
                    widgetManager.add(new GhostItemStackWidget(
                            widgetManager,
                            71 + j * 18,
                            65 + i * 18,
                            germlingStacks.get(index),
                            menu.slots.get(
                                    36 + InventoryPlanter.SLOT_GERMLINGS_1 + index
                            )
                    ));
                }
            }
        }

        // Production
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                int index = j + i * 2;

                if (productionStacks.size() == 4) {
                    widgetManager.add(new GhostItemStackWidget(
                            widgetManager,
                            131 + j * 18,
                            65 + i * 18,
                            productionStacks.get(index),
                            menu.slots.get(
                                    36 + InventoryPlanter.SLOT_PRODUCTION_1 + index
                            )
                    ));
                }
            }
        }

        // Fertilizer
        widgetManager.add(new GhostItemStackWidget(
                widgetManager,
                83,
                22,
                new ItemStack(ModuleCore.getItems().fertilizerCompound),
                menu.slots.get(
                        36 + InventoryPlanter.SLOT_FERTILIZER
                )
        ));
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addClimateLedger(tile);
        ledgerManager.add(
                new FarmLedger(ledgerManager, tile.getFarmLedgerDelegate())
        );
        addOwnerLedger(tile);
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY) {

        super.renderBg(graphics, partialTick, mouseX, mouseY);

        // Fuel remaining
        int fertilizerRemain = tile.getStoredFertilizerScaled(16);

        if (fertilizerRemain > 0) {
            graphics.blit(
                    textureFile,
                    leftPos + 101,
                    topPos + 21 + 17 - fertilizerRemain,
                    imageWidth,
                    17 - fertilizerRemain,
                    4,
                    fertilizerRemain
            );
        }
    }
}
