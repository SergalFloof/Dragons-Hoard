
package dragonshoard.forestry.core.gui.ledgers;

import java.util.List;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Style;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.render.TextureManagerForestry;
import dragonshoard.forestry.core.utils.Translator;

@OnlyIn(Dist.CLIENT)
public class HintLedger extends Ledger {

    private final String hintString;
    private final String hintTooltip;

    public HintLedger(LedgerManager manager, List<String> hints) {
        super(manager, "hint");

        if (hints.isEmpty()) {
            throw new IllegalArgumentException("Hints list must not be empty");
        }

        String hint = hints.get(new Random().nextInt(hints.size()));

        hintString = Translator.translateToLocal("for.hints." + hint + ".desc");
        hintTooltip = Translator.translateToLocal("for.hints." + hint + ".tag");

        Font font = Minecraft.getInstance().font;
        int lineCount = font.getSplitter()
                .splitLines(hintString, maxTextWidth, Style.EMPTY)
                .size();

        maxHeight = (lineCount + 1) * font.lineHeight + 20;
    }

    @Override
    public void draw(int x, int y) {
        // Rendering is handled by the GuiGraphics overload.
    }

    public void draw(GuiGraphics graphics, int x, int y) {
        drawBackground(graphics, x, y);

        drawSprite(
                graphics,
                TextureManagerForestry.getInstance().getDefault("misc/hint"),
                x + 3,
                y + 4
        );

        if (!isFullyOpened()) {
            return;
        }

        drawHeader(
                graphics,
                Translator.translateToLocal("for.gui.didyouknow") + '?',
                x + 22,
                y + 8
        );

        drawSplitText(graphics, hintString, x + 12, y + 20, maxTextWidth);
    }

    @Override
    public String getTooltip() {
        return hintTooltip;
    }
}
