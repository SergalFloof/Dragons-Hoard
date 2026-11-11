
package dragonshoard.forestry.core.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.core.inventory.IInventoryAdapter;
import dragonshoard.forestry.core.tiles.IFilterSlotDelegate;
import dragonshoard.forestry.core.utils.InventoryUtil;

public abstract class EntityMinecartContainerForestry
        extends EntityMinecartForestry
        implements WorldlyContainer, IFilterSlotDelegate {

    private boolean dropContentsWhenDead = true;

    protected EntityMinecartContainerForestry(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        getInternalInventory().readFromNBT(tag);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        getInternalInventory().writeToNBT(tag);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (dropContentsWhenDead
                && !level().isClientSide
                && reason.shouldDestroy()) {
            InventoryUtil.dropInventory(
                    getInternalInventory(), level(), getX(), getY(), getZ());
        }

        super.remove(reason);
    }

    @Override
    protected void applyNaturalSlowdown() {
        int redstoneLevel = 15 - AbstractContainerMenu.getRedstoneSignalFromContainer(this);
        double drag = 0.98F + redstoneLevel * 0.001F;

        setDeltaMovement(
                getDeltaMovement().x * drag,
                0.0D,
                getDeltaMovement().z * drag
        );
    }

    @Override
    public Entity changeDimension(
            net.minecraft.server.level.ServerLevel destination) {
        dropContentsWhenDead = false;
        return super.changeDimension(destination);
    }

    @Override
    public boolean isEmpty() {
        return getInternalInventory().isEmpty();
    }

    @Override
    public boolean stillValid(Player player) {
        return isAlive() && player.distanceToSqr(this) <= 64.0D;
    }

    @Override
    public int getContainerSize() {
        return getInternalInventory().getContainerSize();
    }

    @Override
    public ItemStack getItem(int slot) {
        return getInternalInventory().getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return getInternalInventory().removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return getInternalInventory().removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        getInternalInventory().setItem(slot, stack);
    }

    @Override
    public int getMaxStackSize() {
        return getInternalInventory().getMaxStackSize();
    }

    @Override
    public void startOpen(Player player) {
        getInternalInventory().startOpen(player);
    }

    @Override
    public void stopOpen(Player player) {
        getInternalInventory().stopOpen(player);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(getDisplayName().getString());
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return getInternalInventory().canPlaceItem(slot, stack);
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack stack) {
        return getInternalInventory().canSlotAccept(slotIndex, stack);
    }

    @Override
    public boolean isLocked(int slotIndex) {
        return getInternalInventory().isLocked(slotIndex);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return getInternalInventory().getSlotsForFace(side);
    }

    @Override
    public boolean canPlaceItemThroughFace(
            int slot, ItemStack stack, Direction side) {
        return getInternalInventory().canPlaceItemThroughFace(slot, stack, side);
    }

    @Override
    public boolean canTakeItemThroughFace(
            int slot, ItemStack stack, Direction side) {
        return getInternalInventory().canTakeItemThroughFace(slot, stack, side);
    }

    @Override
    public void setChanged() {
        getInternalInventory().setChanged();
    }

    protected abstract IInventoryAdapter getInternalInventory();


    @Override
    public void clearContent() {
        getInternalInventory().clearContent();
    }
}
