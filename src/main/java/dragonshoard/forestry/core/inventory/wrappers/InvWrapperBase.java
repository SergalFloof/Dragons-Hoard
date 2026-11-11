
package dragonshoard.forestry.core.inventory.wrappers;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public abstract class InvWrapperBase implements Container {

    private final Container inv;
    private final boolean checkItems;

    protected InvWrapperBase(Container inv) {
        this(inv, true);
    }

    protected InvWrapperBase(Container inv, boolean checkItems) {
        this.inv = inv;
        this.checkItems = checkItems;
    }

    public Container getBaseInventory() {
        return inv;
    }

    @Override
    public int getContainerSize() {
        return inv.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return inv.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return inv.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return inv.removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return inv.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        inv.setItem(slot, stack);
    }

    @Override
    public int getMaxStackSize() {
        return inv.getMaxStackSize();
    }

    @Override
    public void setChanged() {
        inv.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return inv.stillValid(player);
    }

    @Override
    public void startOpen(Player player) {
        inv.startOpen(player);
    }

    @Override
    public void stopOpen(Player player) {
        inv.stopOpen(player);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return !checkItems || inv.canPlaceItem(slot, stack);
    }

    @Override
    public void clearContent() {
        inv.clearContent();
    }


    public boolean checkItems() {
        return checkItems;
    }
}
