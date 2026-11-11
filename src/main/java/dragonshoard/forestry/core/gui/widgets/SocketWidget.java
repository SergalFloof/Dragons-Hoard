
package dragonshoard.forestry.core.gui.widgets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.ChatFormatting;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.circuits.ISocketable;
import dragonshoard.forestry.core.circuits.ISolderingIron;
import dragonshoard.forestry.core.circuits.ItemCircuitBoard;
import dragonshoard.forestry.core.gui.IContainerSocketed;
import dragonshoard.forestry.core.gui.tooltips.ToolTip;
import dragonshoard.forestry.core.utils.ItemTooltipUtil;
import dragonshoard.forestry.core.utils.Translator;

public class SocketWidget extends Widget {

	private final ISocketable tile;
	private final int slot;

	public SocketWidget(WidgetManager manager, int xPos, int yPos, ISocketable tile, int slot) {
		super(manager, xPos, yPos);
		this.tile = tile;
		this.slot = slot;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void draw(GuiGraphics graphics, int startX, int startY) {
		ItemStack socketStack = tile.getSocket(slot);
		if (!socketStack.isEmpty()) {
			graphics.renderItem(socketStack, startX + xPos, startY + yPos);
		}
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ToolTip getToolTip(int mouseX, int mouseY) {
		return toolTip;
	}

	private final ToolTip toolTip = new ToolTip(250) {
		@Override
		@OnlyIn(Dist.CLIENT)
		public void refresh() {
			toolTip.clear();

			ItemStack stack = tile.getSocket(slot);
			if (!stack.isEmpty()) {
				toolTip.add(ItemTooltipUtil.getInformation(stack));
				toolTip.add(ChatFormatting.ITALIC
						+ Translator.translateToLocal("for.gui.socket.remove"));
			} else {
				toolTip.add(Translator.translateToLocal("for.gui.emptysocket"));
			}
		}
	};


	@Override
	public void handleMouseClick(int mouseX, int mouseY, int mouseButton) {
		if (manager.minecraft.player == null) {
			return;
		}

		AbstractContainerMenu container = manager.gui.getContainer();
		ItemStack itemStack = container.getCarried();

		if (itemStack.isEmpty()) {
			return;
		}

		Item held = itemStack.getItem();

		if (!(container instanceof IContainerSocketed containerSocketed)) {
			return;
		}

		// Insert chipsets.
		if (held instanceof ItemCircuitBoard) {
			containerSocketed.handleChipsetClick(slot);
		} else if (held instanceof ISolderingIron) {
			containerSocketed.handleSolderingIronClick(slot);
		}
	}

}
