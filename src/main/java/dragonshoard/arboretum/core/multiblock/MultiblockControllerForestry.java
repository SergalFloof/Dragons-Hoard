
package dragonshoard.arboretum.core.multiblock;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.Multiset;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.core.IErrorLogicSource;
import dragonshoard.arboretum.api.core.ILocatable;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.core.inventory.FakeInventoryAdapter;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.core.owner.IOwnedTile;
import dragonshoard.arboretum.core.owner.IOwnerHandler;
import dragonshoard.arboretum.core.owner.OwnerHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public abstract class MultiblockControllerForestry extends MultiblockControllerBase
        implements WorldlyContainer, IOwnedTile, IErrorLogicSource, ILocatable {

    private final OwnerHandler ownerHandler;
    private final IErrorLogic errorLogic;

    protected MultiblockControllerForestry(Level world) {
        super(world);

        this.ownerHandler = new OwnerHandler();
        this.errorLogic = ForestryAPI.errorStateRegistry.createErrorLogic();
    }

    @Override
    public IOwnerHandler getOwnerHandler() {
        return ownerHandler;
    }

    @Override
    public IErrorLogic getErrorLogic() {
        return errorLogic;
    }

    @Override
    public BlockPos getCoordinates() {
        return getReferenceCoord();
    }

    @Override
    public Level getWorldObj() {
        return world;
    }

    @Override
    protected void onMachineAssembled() {
        super.onMachineAssembled();

        if (world.isClientSide) {
            return;
        }

        Multiset<GameProfile> owners = HashMultiset.create();

        for (IMultiblockComponent part : connectedParts) {
            GameProfile owner = part.getOwner();

            if (owner != null) {
                owners.add(owner);
            }
        }

        GameProfile owner = null;
        int max = 0;

        for (Multiset.Entry<GameProfile> entry : owners.entrySet()) {
            int count = entry.getCount();

            if (count > max) {
                max = count;
                owner = entry.getElement();
            }
        }

        if (owner != null) {
            getOwnerHandler().setOwner(owner);
        }
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag data) {
        ownerHandler.writeToNBT(data);
        return data;
    }

    @Override
    public void readFromNBT(CompoundTag data) {
        ownerHandler.readFromNBT(data);
    }

    public IInventoryAdapter getInternalInventory() {
        return FakeInventoryAdapter.instance();
    }

    @Override
    public void setChanged() {
        getInternalInventory().setChanged();
    }

    @Override
    public final int getContainerSize() {
        return getInternalInventory().getContainerSize();
    }

    @Override
    public final ItemStack getItem(int slot) {
        return getInternalInventory().getItem(slot);
    }

    @Override
    public final ItemStack removeItem(int slot, int amount) {
        return getInternalInventory().removeItem(slot, amount);
    }

    @Override
    public final ItemStack removeItemNoUpdate(int slot) {
        return getInternalInventory().removeItemNoUpdate(slot);
    }

    @Override
    public final void setItem(int slot, ItemStack stack) {
        getInternalInventory().setItem(slot, stack);
    }

    @Override
    public final int getMaxStackSize() {
        return getInternalInventory().getMaxStackSize();
    }

    @Override
    public final void startOpen(Player player) {
        getInternalInventory().startOpen(player);
    }

    @Override
    public final void stopOpen(Player player) {
        getInternalInventory().stopOpen(player);
    }

    @Override
    public final boolean stillValid(Player player) {
        return getInternalInventory().stillValid(player);
    }

    @Override
    public final boolean canPlaceItem(int slot, ItemStack stack) {
        return getInternalInventory().canPlaceItem(slot, stack);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return getInternalInventory().getSlotsForFace(side);
    }

    @Override
    public final boolean canPlaceItemThroughFace(
            int slot,
            ItemStack stack,
            Direction side) {
        return getInternalInventory().canPlaceItemThroughFace(slot, stack, side);
    }

    @Override
    public final boolean canTakeItemThroughFace(
            int slot,
            ItemStack stack,
            Direction side) {
        return getInternalInventory().canTakeItemThroughFace(slot, stack, side);
    }

    @Override
    public void clearContent() {
        getInternalInventory().clearContent();
    }
}
