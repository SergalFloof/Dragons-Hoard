
package dragonshoard.forestry.core.gui.ledgers;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.render.TextureManagerForestry;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.energy.EnergyManager;

public class PowerLedger extends Ledger {
    private final EnergyManager energyManager;

    public PowerLedger(LedgerManager manager, EnergyManager energyManager) {
        super(manager, "power");
        this.energyManager = energyManager;
        maxHeight = 94;
    }

    @Override
    public void draw(int x, int y) {
        // Rendering is handled by the GuiGraphics overload.
    }

    public void draw(GuiGraphics graphics, int x, int y) {
        // Draw background
        drawBackground(graphics, x, y);

        // Draw icon
        TextureAtlasSprite energyIcon =
                TextureManagerForestry.getInstance().getDefault("misc/energy");
        drawSprite(graphics, energyIcon, x + 3, y + 4);

        if (!isFullyOpened()) {
            return;
        }

        int xHeader = x + 22;
        int xBody = x + 12;

        drawHeader(graphics, Translator.translateToLocal("for.gui.energy"), xHeader, y + 8);

        drawSubheader(graphics, Translator.translateToLocal("for.gui.stored") + ':', xBody, y + 20);
        drawText(graphics,
                Config.energyDisplayMode.formatEnergyValue(energyManager.getEnergyStored()),
                xBody, y + 32);

        drawSubheader(graphics, Translator.translateToLocal("for.gui.maxenergy") + ':', xBody, y + 44);
        drawText(graphics,
                Config.energyDisplayMode.formatEnergyValue(energyManager.getMaxEnergyStored()),
                xBody, y + 56);

        drawSubheader(graphics, Translator.translateToLocal("for.gui.maxenergyreceive") + ':', xBody, y + 68);
        drawText(graphics,
                Config.energyDisplayMode.formatEnergyValue(energyManager.getMaxEnergyReceived()),
                xBody, y + 80);
    }

    @Override
    public String getTooltip() {
        return Config.energyDisplayMode.formatEnergyValue(energyManager.getEnergyStored());
    }
}
