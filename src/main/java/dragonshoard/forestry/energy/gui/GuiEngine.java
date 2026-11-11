
package dragonshoard.forestry.energy.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.inventory.AbstractContainerMenu;

import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.gui.GuiForestryTitled;
import dragonshoard.forestry.core.gui.ledgers.Ledger;
import dragonshoard.forestry.core.render.TextureManagerForestry;
import dragonshoard.forestry.core.tiles.TileEngine;
import dragonshoard.forestry.core.utils.Translator;

public abstract class GuiEngine<
        C extends AbstractContainerMenu,
        I extends TileEngine> extends GuiForestryTitled<C> {

    protected final I tile;

    protected GuiEngine(
            String texture,
            C container,
            I tile,
            net.minecraft.world.entity.player.Inventory playerInventory,
            net.minecraft.network.chat.Component title) {

        super(texture, container, playerInventory, title, tile);
        this.tile = tile;
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
    }

    protected class EngineLedger extends Ledger {

        public EngineLedger() {
            super(ledgerManager, "power");
            maxHeight = 94;
        }

        @Override
        public void draw(int x, int y) {
            // This method is retained for compatibility with Ledger.
            // The actual drawing implementation is in draw(GuiGraphics, ...).
        }

        public void draw(GuiGraphics graphics, int x, int y) {
            drawBackground(graphics, x, y);

            drawSprite(
                    graphics,
                    TextureManagerForestry.getInstance().getDefault("misc/energy"),
                    x + 3,
                    y + 4
            );

            if (!isFullyOpened()) {
                return;
            }

            drawHeader(
                    graphics,
                    Translator.translateToLocal("for.gui.energy"),
                    x + 22,
                    y + 8
            );

            drawSubheader(
                    graphics,
                    Translator.translateToLocal("for.gui.currentOutput") + ':',
                    x + 22,
                    y + 20
            );

            drawText(
                    graphics,
                    Config.energyDisplayMode.formatRate(tile.getCurrentOutput()),
                    x + 22,
                    y + 32
            );

            drawSubheader(
                    graphics,
                    Translator.translateToLocal("for.gui.stored") + ':',
                    x + 22,
                    y + 44
            );

            drawText(
                    graphics,
                    Config.energyDisplayMode.formatEnergyValue(
                            tile.getEnergyManager().getEnergyStored()
                    ),
                    x + 22,
                    y + 56
            );

            drawSubheader(
                    graphics,
                    Translator.translateToLocal("for.gui.heat") + ':',
                    x + 22,
                    y + 68
            );

            drawText(
                    graphics,
                    (double) tile.getHeat() / 10.0 + 20.0 + " C",
                    x + 22,
                    y + 80
            );
        }

        @Override
        public String getTooltip() {
            return Config.energyDisplayMode.formatRate(
                    tile.getCurrentOutput()
            );
        }
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addHintLedger(tile.getHintKey());
        ledgerManager.add(new EngineLedger());
    }
}
