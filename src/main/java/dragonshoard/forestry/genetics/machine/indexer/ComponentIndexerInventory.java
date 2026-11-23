
package dragonshoard.forestry.genetics.machine.indexer;

import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventory;
import dragonshoard.forestry.core.machines.inventory.SetList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;

public abstract class ComponentIndexerInventory<T> extends ComponentInventory {

    protected int guiRefreshCounter;
    protected List<Integer> sortedInventory;

    private final int indexerSize;
    private final List<ItemStack> indexerInventory;

    @Nullable
    private T sortingMode;

    private boolean needsSorting;

    public ComponentIndexerInventory(final Machine machine) {
        super(machine);
        this.indexerSize = -1;
        this.guiRefreshCounter = 0;
        this.indexerInventory = new SetList<>();
        this.sortedInventory = new SetList<>();
        this.needsSorting = true;
    }

    @Override
    public int getContainerSize() {
        if (this.indexerSize > 0) {
            return this.indexerSize + 1;
        }
        return this.indexerInventory.size() + 1;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.indexerInventory) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(final int index) {
        if (index >= 0 && index < this.indexerInventory.size()) {
            return this.indexerInventory.get(index);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(final int index, final int amount) {
        ItemStack stackInSlot = this.getItem(index);

        if (!stackInSlot.isEmpty()) {
            ItemStack returnStack = stackInSlot.copy();
            this.setItem(index, ItemStack.EMPTY);
            return returnStack;
        }

        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(final int index) {
        if (index >= 0 && index < this.indexerInventory.size()) {
            ItemStack stack = this.indexerInventory.set(index, ItemStack.EMPTY);
            this.needsSorting = true;
            return stack;
        }

        return ItemStack.EMPTY;
    }

    @Override
    public void setItem(final int index, final ItemStack itemStack) {
        if (index >= 0 && index < this.indexerInventory.size()) {
            this.indexerInventory.set(index, itemStack);
        } else if (!itemStack.isEmpty()) {
            this.indexerInventory.add(itemStack);
        }

        this.needsSorting = true;
        this.setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public boolean stillValid(final Player player) {
        return true;
    }

    @Override
    public boolean canPlaceItem(final int index, final ItemStack stack) {
        return true;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        ++this.guiRefreshCounter;
    }

    @Override
    public void clearContent() {
        this.indexerInventory.clear();
        this.needsSorting = true;
        this.setChanged();
    }

    @Nullable
    public T getMode() {
        return this.sortingMode;
    }

    public void setMode(final T mode) {
        this.sortingMode = mode;
        this.needsSorting = true;
    }

    @Override
    public CompoundTag writeToNBT(final CompoundTag nbt) {
        CompoundTag compound = super.writeToNBT(nbt);
        ListTag indexerNBT = new ListTag();

        for (ItemStack item : this.indexerInventory) {
            indexerNBT.add(item.save(new CompoundTag()));
        }

        compound.put("indexer", indexerNBT);
        return compound;
    }

    @Override
    public void readFromNBT(final CompoundTag nbt) {
        super.readFromNBT(nbt);

        ListTag indexerNBT = nbt.getList("indexer", 10);
        this.indexerInventory.clear();

        for (int i = 0; i < indexerNBT.size(); ++i) {
            CompoundTag itemNBT = indexerNBT.getCompound(i);
            this.indexerInventory.add(ItemStack.of(itemNBT));
        }

        this.needsSorting = true;
        this.setChanged();
    }

    public abstract void Sort();

    public List<ItemStack> getIndexerInventory() {
        return this.indexerInventory;
    }

    @Nullable
    public T getSortingMode() {
        return this.sortingMode;
    }

    public boolean isNeedsSorting() {
        return this.needsSorting;
    }

    public void setNeedsSorting(final boolean needsSorting) {
        this.needsSorting = needsSorting;
    }

    public int getGuiRefreshCounter() {
        return this.guiRefreshCounter;
    }

    public List<Integer> getSortedInventory() {
        return this.sortedInventory;
    }
}
