
package dragonshoard.forestry.core.gui.ledgers;

import javax.annotation.Nullable;

import net.minecraft.client.gui.GuiGraphics;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.core.IErrorState;
import dragonshoard.forestry.core.utils.StringUtil;
import dragonshoard.forestry.core.utils.Translator;

/**
 * A ledger displaying error messages and help text.
 */
@OnlyIn(Dist.CLIENT)
public class ErrorLedger extends Ledger {

    @Nullable
    private IErrorState state;

    public ErrorLedger(LedgerManager manager) {
        super(manager, "error", false);
        maxHeight = 72;
    }

    public void setState(@Nullable IErrorState state) {
        this.state = state;

        if (state != null) {
            int lineHeight = StringUtil.getLineHeight(
                    maxTextWidth,
                    getTooltip(),
                    Translator.translateToLocal(state.getUnlocalizedHelp())
            );
            maxHeight = lineHeight + 20;
        }
    }

    @Override
    public void draw(int x, int y) {
        // Rendering is performed by the GuiGraphics overload.
    }

    public void draw(GuiGraphics graphics, int x, int y) {
        if (state == null) {
            return;
        }

        drawBackground(graphics, x, y);
        y += 4;

        int xIcon = x + 5;
        int xBody = x + 14;
        int xHeader = x + 24;

        drawSprite(graphics, state.getSprite(), xIcon, y);
        y += 4;

        if (isFullyOpened()) {
            y += drawHeader(graphics, getTooltip(), xHeader, y);
            y += 4;

            String helpString =
                    Translator.translateToLocal(state.getUnlocalizedHelp());

            drawSplitText(graphics, helpString, xBody, y, maxTextWidth);
        }
    }

    @Override
    public boolean isVisible() {
        return state != null;
    }

    @Override
    public String getTooltip() {
        if (state == null) {
            return "";
        }

        return Translator.translateToLocal(state.getUnlocalizedDescription());
    }
}
