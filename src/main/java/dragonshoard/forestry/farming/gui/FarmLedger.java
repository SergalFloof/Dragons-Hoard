
package dragonshoard.forestry.farming.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

import dragonshoard.forestry.core.gui.ledgers.IGuiGraphicsLedger;
import dragonshoard.forestry.core.gui.ledgers.Ledger;
import dragonshoard.forestry.core.gui.ledgers.LedgerManager;
import dragonshoard.forestry.core.utils.StringUtil;
import dragonshoard.forestry.core.utils.Translator;

public class FarmLedger extends Ledger implements IGuiGraphicsLedger {

    private static final ResourceLocation WATER_BUCKET =
            new ResourceLocation("minecraft", "item/water_bucket");

    private final IFarmLedgerDelegate delegate;

    public FarmLedger(
            LedgerManager ledgerManager,
            IFarmLedgerDelegate delegate
    ) {
        super(ledgerManager, "farm");
        this.delegate = delegate;

        int titleHeight = StringUtil.getLineHeight(maxTextWidth, getTooltip());
        this.maxHeight = titleHeight + 110;
    }

    @Override
    public void draw(GuiGraphics graphics, int x, int y) {
        drawBackground(graphics, x, y);
        y += 4;

        int xIcon = x + 3;
        int xBody = x + 10;
        int xHeader = x + 22;

        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS)
                .apply(WATER_BUCKET);

        drawSprite(graphics, sprite, xIcon, y);
        y += 4;

        if (!isFullyOpened()) {
            return;
        }

        y += drawHeader(
                graphics,
                Translator.translateToLocal("for.gui.hydration"),
                xHeader,
                y
        );
        y += 4;

        y += drawSubheader(
                graphics,
                Translator.translateToLocal("for.gui.hydr.heat") + ':',
                xBody,
                y
        );
        y += 3;
        y += drawText(
                graphics,
                StringUtil.floatAsPercent(delegate.getHydrationTempModifier()),
                xBody,
                y
        );
        y += 3;

        y += drawSubheader(
                graphics,
                Translator.translateToLocal("for.gui.hydr.humid") + ':',
                xBody,
                y
        );
        y += 3;
        y += drawText(
                graphics,
                StringUtil.floatAsPercent(delegate.getHydrationHumidModifier()),
                xBody,
                y
        );
        y += 3;

        y += drawSubheader(
                graphics,
                Translator.translateToLocal("for.gui.hydr.rainfall") + ':',
                xBody,
                y
        );
        y += 3;
        y += drawText(
                graphics,
                StringUtil.floatAsPercent(delegate.getHydrationRainfallModifier())
                        + " (" + delegate.getDrought() + " d)",
                xBody,
                y
        );
        y += 3;

        y += drawSubheader(
                graphics,
                Translator.translateToLocal("for.gui.hydr.overall") + ':',
                xBody,
                y
        );
        y += 3;

        drawText(
                graphics,
                StringUtil.floatAsPercent(delegate.getHydrationModifier()),
                xBody,
                y
        );
    }

    @Override
    public String getTooltip() {
        float hydrationModifier = delegate.getHydrationModifier();
        return StringUtil.floatAsPercent(hydrationModifier)
                + ' '
                + Translator.translateToLocal("for.gui.hydration");
    }
    
    @Override
    public void draw(int x, int y) {
        // LedgerManager calls the GuiGraphics overload for this ledger.
    }
}
