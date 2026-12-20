package dragonshoard.arboretum.core.gui.minecraft.control;

import dragonshoard.arboretum.core.genetics.IItemStackRepresentitive;
import dragonshoard.arboretum.core.gui.controls.tab.ControlTab;
import dragonshoard.arboretum.core.gui.controls.tab.ControlTabBar;
import dragonshoard.arboretum.core.gui.geometry.Point;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlTabIcon<T> extends ControlTab<T> {
	private final ControlItemDisplay item;

	public ControlTabIcon(final int x, final int y, final int w, final int h, final T value) {
		super(x, y, w, h, value);
		this.item = new ControlItemDisplay(this, -8 + w / 2, -8 + h / 2);
		this.item.setHasTooltip(false);
	}

	public ItemStack getItemStack() {
		if (this.value instanceof IItemStackRepresentitive) {
			return ((IItemStackRepresentitive) this.value).getItemStackRepresentitive();
		}
		return ItemStack.EMPTY;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void onUpdateClient() {
		super.onUpdateClient();
		this.item.setItemStack(this.getItemStack());
		ControlTabBar parent = (ControlTabBar) this.getParent();
		final int x = parent.getDirection().x();
		boolean selected = this.isCurrentSelection() || this.isMouseOver();
		int xOffset = selected ? 0 : (-4 * x);
		Point offset = new Point(xOffset, 0);
		this.item.setOffset(offset);
	}

	public boolean hasOutline() {
		return false;
	}

	public int getOutlineColour() {
		return 16777215;
	}
}
