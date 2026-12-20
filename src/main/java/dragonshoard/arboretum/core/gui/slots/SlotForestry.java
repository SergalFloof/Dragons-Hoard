
package dragonshoard.arboretum.core.gui.slots;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.gui.tooltips.IToolTipProvider;
import dragonshoard.arboretum.core.gui.tooltips.ToolTip;
import dragonshoard.arboretum.core.render.TextureManagerForestry;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Forestry slot implementation supporting phantom slots, custom stack limits,
 * shift-click restrictions, and tooltips.
 */
public class SlotForestry extends Slot implements IToolTipProvider {

    private boolean phantom;
    private boolean canAdjustPhantom = true;
    private boolean canShift = true;
    private int stackLimit = -1;

    @Nullable
    private ToolTip toolTips;

    public SlotForestry(Container inventory, int slotIndex, int x, int y) {
        super(inventory, slotIndex, x, y);

    }

    public SlotForestry setPhantom() {
        this.phantom = true;
        return this;
    }

    public SlotForestry blockShift() {
        this.canShift = false;
        return this;
    }

    @Override
    public void set(ItemStack stack) {
        if (!this.phantom || this.canAdjustPhantom) {
            super.set(stack);
        }
    }

    public SlotForestry setCanAdjustPhantom(boolean canAdjust) {
        this.canAdjustPhantom = canAdjust;
        return this;
    }

    public SlotForestry setStackLimit(int limit) {
        this.stackLimit = limit;
        return this;
    }

    public boolean isPhantom() {
        return this.phantom;
    }

    public boolean canAdjustPhantom() {
        return this.canAdjustPhantom;
    }

    @Override
    public boolean mayPickup(Player player) {
        return !this.phantom;
    }

    public boolean canShift() {
        return this.canShift;
    }

    @Override
    public int getMaxStackSize() {
        return this.stackLimit < 0
                ? super.getMaxStackSize()
                : this.stackLimit;
    }

    public void setToolTips(ToolTip toolTips) {
        this.toolTips = toolTips;
    }

    @Nullable
    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        return this.toolTips;
    }

    @Override
    public boolean isToolTipVisible() {
        return getItem().isEmpty();
    }

    @Override
    public boolean isMouseOver(int mouseX, int mouseY) {
        return mouseX >= x
                && mouseX < x + 16
                && mouseY >= y
                && mouseY < y + 16;
    }
}
