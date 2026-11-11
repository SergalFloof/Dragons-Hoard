
package dragonshoard.forestry.core.gui.ledgers;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.core.tiles.IClimatised;
import dragonshoard.forestry.core.utils.StringUtil;
import dragonshoard.forestry.core.utils.Translator;

/**
 * A ledger containing climate information.
 */
@OnlyIn(Dist.CLIENT)
public class ClimateLedger extends Ledger {

    private final IClimatised tile;

    public ClimateLedger(LedgerManager manager, IClimatised tile) {
        super(manager, "climate");
        this.tile = tile;
        maxHeight = 72;
    }

    @Override
    public void draw(int x, int y) {
        // The legacy Ledger interface doesn't pass GuiGraphics.
        // Rendering should be routed through draw(GuiGraphics, x, y).
    }

    public void draw(GuiGraphics graphics, int x, int y) {
        EnumTemperature temperature = tile.getTemperature();

        drawBackground(graphics, x, y);
        drawSprite(graphics, temperature.getSprite(), x + 3, y + 4);

        if (!isFullyOpened()) {
            return;
        }

        drawHeader(graphics,
                Translator.translateToLocal("for.gui.climate"),
                x + 22, y + 8);

        drawSubheader(graphics,
                Translator.translateToLocal("for.gui.temperature") + ':',
                x + 22, y + 20);

        drawText(graphics,
                AlleleManager.climateHelper.toDisplay(temperature) + ' '
                        + StringUtil.floatAsPercent(tile.getExactTemperature()),
                x + 22, y + 32);

        drawSubheader(graphics,
                Translator.translateToLocal("for.gui.humidity") + ':',
                x + 22, y + 44);

        drawText(graphics,
                AlleleManager.climateHelper.toDisplay(tile.getHumidity()) + ' '
                        + StringUtil.floatAsPercent(tile.getExactHumidity()),
                x + 22, y + 56);
    }

    @Override
    public String getTooltip() {
        return "T: "
                + AlleleManager.climateHelper.toDisplay(tile.getTemperature())
                + " / H: "
                + AlleleManager.climateHelper.toDisplay(tile.getHumidity());
    }
}
