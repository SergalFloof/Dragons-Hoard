package dragonshoard.arboretum.core.inventory;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.core.tiles.IFilterSlotDelegate;

import javax.annotation.Nullable;
import java.util.Random;

import net.minecraft.core.NonNullList;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

public abstract class ItemInventory implements Container, IFilterSlotDelegate, ICapabilityProvider {
    private static final String KEY_SLOTS = "Slots";
    private static final String KEY_UID = "UID";
    private static final Random RAND = new Random();

    private final IItemHandler itemHandler = new InvWrapper(this);

    protected final Player player;
    private final ItemStack parent;
    private final NonNullList<ItemStack> inventoryStacks;

    public ItemInventory(Player player, int size, ItemStack parent) {
        Preconditions.checkArgument(!parent.isEmpty(), "Parent cannot be empty.");

        this.player = player;
        this.parent = parent;
        this.inventoryStacks = NonNullList.withSize(size, ItemStack.EMPTY);

        CompoundTag tag = parent.getTag();
        if (tag == null) {
            tag = new CompoundTag();
            parent.setTag(tag);
        }

        setUID(tag);

        CompoundTag slotsTag = tag.getCompound(KEY_SLOTS);
        for (int i = 0; i < inventoryStacks.size(); i++) {
            String slotKey = getSlotNBTKey(i);
            if (slotsTag.contains(slotKey, CompoundTag.TAG_COMPOUND)) {
                inventoryStacks.set(i, ItemStack.of(slotsTag.getCompound(slotKey)));
            } else {
                inventoryStacks.set(i, ItemStack.EMPTY);
            }
        }
    }

    public static int getOccupiedSlotCount(ItemStack itemStack) {
        if (!itemStack.hasTag()) {
            return 0;
        }
        return itemStack.getTag().getCompound(KEY_SLOTS).getAllKeys().size();
    }

    private void setUID(CompoundTag tag) {
        if (!tag.contains(KEY_UID)) {
            tag.putInt(KEY_UID, RAND.nextInt());
        }
    }

    public boolean isParentItemInventory(ItemStack itemStack) {
        return isSameItemInventory(getParent(), itemStack);
    }

    protected ItemStack getParent() {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = player.getItemInHand(hand);
            if (isSameItemInventory(held, parent)) {
                return held;
            }
        }
        return parent;
    }

    @Nullable
    protected InteractionHand getHand() {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = player.getItemInHand(hand);
            if (isSameItemInventory(held, parent)) {
                return hand;
            }
        }
        return null;
    }

    private static boolean isSameItemInventory(ItemStack base, ItemStack comparison) {
        if (base.isEmpty() || comparison.isEmpty()) {
            return false;
        }

        if (base.getItem() != comparison.getItem()) {
            return false;
        }

        if (!base.hasTag() || !comparison.hasTag()) {
            return false;
        }

        CompoundTag baseTag = base.getTag();
        CompoundTag comparisonTag = comparison.getTag();

        if (!baseTag.contains(KEY_UID) || !comparisonTag.contains(KEY_UID)) {
            return false;
        }

        return baseTag.getInt(KEY_UID) == comparisonTag.getInt(KEY_UID);
    }

    private void writeToParentNBT() {
        ItemStack parentStack = getParent();

        CompoundTag tag = parentStack.getTag();
        if (tag == null) {
            tag = new CompoundTag();
            parentStack.setTag(tag);
        }

        CompoundTag slotsTag = new CompoundTag();
        for (int i = 0; i < getContainerSize(); i++) {
            ItemStack stack = getItem(i);
            if (!stack.isEmpty()) {
                slotsTag.put(getSlotNBTKey(i), stack.save(new CompoundTag()));
            }
        }

        tag.put(KEY_SLOTS, slotsTag);
        onWriteNBT(tag);
    }

    private static String getSlotNBTKey(int index) {
        return Integer.toString(index, Character.MAX_RADIX);
    }

    protected void onWriteNBT(CompoundTag tag) {
    }

    public void onSlotClick(int slotIndex, Player player) {
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : inventoryStacks) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        ItemStack stack = ContainerHelper.removeItem(inventoryStacks, index, count);
        if (!stack.isEmpty()) {
            setChanged();
        }
        return stack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        ItemStack stack = inventoryStacks.get(index);
        if (!stack.isEmpty()) {
            inventoryStacks.set(index, ItemStack.EMPTY);
        }
        return stack;
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        inventoryStacks.set(index, stack);

        ItemStack parentStack = getParent();
        CompoundTag tag = parentStack.getTag();
        if (tag == null) {
            tag = new CompoundTag();
            parentStack.setTag(tag);
        }

        CompoundTag slotsTag = tag.getCompound(KEY_SLOTS);
        String slotKey = getSlotNBTKey(index);

        if (stack.isEmpty()) {
            slotsTag.remove(slotKey);
        } else {
            slotsTag.put(slotKey, stack.save(new CompoundTag()));
        }

        tag.put(KEY_SLOTS, slotsTag);
    }

    @Override
    public ItemStack getItem(int index) {
        return inventoryStacks.get(index);
    }

    @Override
    public int getContainerSize() {
        return inventoryStacks.size();
    }


    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void setChanged() {
        writeToParentNBT();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public boolean canPlaceItem(int slotIndex, ItemStack stack) {
        return canSlotAccept(slotIndex, stack);
    }

    @Override
    public void startOpen(Player player) {
    }

    @Override
    public void stopOpen(Player player) {
    }

    /* IFilterSlotDelegate */

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack stack) {
        return true;
    }

    @Override
    public boolean isLocked(int slotIndex) {
        return false;
    }

    /* Container fields */


    @Override
    public void clearContent() {
        for (int i = 0; i < inventoryStacks.size(); i++) {
            inventoryStacks.set(i, ItemStack.EMPTY);
        }
        setChanged();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return LazyOptional.of(() -> itemHandler).cast();
        }
        return LazyOptional.empty();
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }
}