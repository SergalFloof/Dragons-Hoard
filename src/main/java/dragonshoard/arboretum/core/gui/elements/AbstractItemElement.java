
package dragonshoard.arboretum.core.gui.elements;

import java.util.List;

import dragonshoard.arboretum.core.utils.ItemTooltipUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractItemElement extends GuiElement {

	public AbstractItemElement(int xPos, int yPos, int width, int height) {
		super(xPos, yPos, width, height);
	}

	public AbstractItemElement(int xPos, int yPos) {
		super(xPos, yPos, 16, 16);
	}

	@Override
	public void drawElement(GuiGraphics graphics, int mouseX, int mouseY) {
		ItemStack itemStack = getStack();

		if (!itemStack.isEmpty()) {
			graphics.renderItem(itemStack, 0, 0);
			graphics.renderItemDecorations(
					Minecraft.getInstance().font,
					itemStack,
					0,
					0);
		}
	}



	@Override
	public List<String> getTooltip(int mouseX, int mouseY) {
		ItemStack itemStack = getStack();
		return ItemTooltipUtil.getInformation(itemStack)
				.stream()
				.map(Component::getString)
				.toList();
	}



	@Override
	public boolean hasTooltip() {
		return true;
	}

	protected abstract ItemStack getStack();
}
