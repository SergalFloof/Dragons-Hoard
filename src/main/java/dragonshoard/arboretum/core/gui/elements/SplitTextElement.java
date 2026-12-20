
package dragonshoard.arboretum.core.gui.elements;

import com.google.common.collect.ImmutableMap;

import dragonshoard.arboretum.api.gui.GuiElementAlignment;
import dragonshoard.arboretum.api.gui.ITextElement;
import dragonshoard.arboretum.api.gui.style.ITextStyle;
import dragonshoard.arboretum.core.utils.GuiElementUtil;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SplitTextElement extends GuiElement implements ITextElement {

	private final List<String> lines = new ArrayList<>();
	private String rawText;
	private ITextStyle style;

	public SplitTextElement(
			int xPos,
			int yPos,
			int width,
			String rawText,
			GuiElementAlignment align,
			ITextStyle style) {
		super(xPos, yPos, width, 0);
		this.rawText = rawText;
		this.style = style;
		setAlign(align);
		rebuildLines();
	}




	private void rebuildLines() {
		lines.clear();

		Font font = LabelElement.FONT;
		String formattedText = GuiElementUtil.getFormattedString(style, rawText);

		for (net.minecraft.network.chat.FormattedText line :
			font.getSplitter().splitLines(formattedText, width, Style.EMPTY)) {
			lines.add(line.getString());
		}

		setHeight(lines.size() * font.lineHeight);
	}




	@Override
	public Collection<String> getLines() {
		return lines;
	}

	@Override
	public ITextElement setText(String text) {
		rawText = text;
		rebuildLines();
		return this;
	}

	@Override
	public Map<ITextStyle, String> getRawLines() {
		return ImmutableMap.of(style, rawText);
	}

	@Override
	public void drawElement(int mouseX, int mouseY) {
		// Retained for compatibility with the existing GUI element interface.
	}

	@Override
	public void drawElement(GuiGraphics graphics, int mouseX, int mouseY) {
		Font font = LabelElement.FONT;
		int posY = 0;

		for (String line : lines) {
			int posX = (int) ((width - font.width(line)) * getAlign().getXOffset());

			graphics.drawString(
					font,
					line,
					posX,
					posY,
					style.getColor(),
					false
					);

			posY += font.lineHeight;
		}
	}
}
