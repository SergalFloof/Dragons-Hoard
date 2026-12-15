package dragonshoard.forestry.core.multiblock;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.core.util.CorePlayerUtil;
import dragonshoard.forestry.api.core.ILocatable;
import dragonshoard.forestry.api.multiblock.IMultiblockLogic;
import dragonshoard.forestry.api.multiblock.MultiblockTileEntityBase;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.GuiHandler;
import dragonshoard.forestry.core.gui.IGuiHandlerTile;
import dragonshoard.forestry.core.inventory.FakeInventoryAdapter;
import dragonshoard.forestry.core.inventory.IInventoryAdapter;
import dragonshoard.forestry.core.tiles.IFilterSlotDelegate;
import dragonshoard.forestry.core.utils.PlayerUtil;

public abstract class MultiblockTileEntityForestry<T extends IMultiblockLogic>
        extends MultiblockTileEntityBase<T>
        implements WorldlyContainer, IFilterSlotDelegate, ILocatable, IGuiHandlerTile {

    @Nullable
    private GameProfile owner;

    public MultiblockTileEntityForestry(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            T multiblockLogic) {
        super(type, pos, state, multiblockLogic);
    }

    /**
     * Called by a structure block when it is right clicked by a player.
     */
    public void openGui(Player player) {
        GuiHandler.openGui(player, this, 0);
    }

    @Override
    public void load(CompoundTag data) {
        super.load(data);

        if (data.contains("owner")) {
            CompoundTag ownerNbt = data.getCompound("owner");
            this.owner = CorePlayerUtil.readGameProfileFromNBT(ownerNbt);
        }

        getInternalInventory().readFromNBT(data);
    }

    @Override
    public void saveAdditional(CompoundTag data) {
        super.saveAdditional(data);

        if (this.owner != null) {
            CompoundTag ownerNbt = new CompoundTag();
            CorePlayerUtil.writeGameProfile(ownerNbt, owner);
            data.put("owner", ownerNbt);
        }

        getInternalInventory().writeToNBT(data);
    }

    /* Inventory */

    public IInventoryAdapter getInternalInventory() {
        return FakeInventoryAdapter.instance();
    }

    public boolean allowsAutomation() {
        return false;
    }

    @Override
    public boolean isEmpty() {
        return getInternalInventory().isEmpty();
    }

    @Override
    public final int getContainerSize() {
        return getInternalInventory().getContainerSize();
    }

    @Override
    public final ItemStack getItem(int slotIndex) {
        return getInternalInventory().getItem(slotIndex);
    }

    @Override
    public final ItemStack removeItem(int slotIndex, int amount) {
        return getInternalInventory().removeItem(slotIndex, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slotIndex) {
        return getInternalInventory().removeItemNoUpdate(slotIndex);
    }

    @Override
    public final void setItem(int slotIndex, ItemStack itemStack) {
        getInternalInventory().setItem(slotIndex, itemStack);
        setChanged();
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
    public final boolean canPlaceItem(int slotIndex, ItemStack itemStack) {
        return getInternalInventory().canPlaceItem(slotIndex, itemStack);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (allowsAutomation()) {
            return getInternalInventory().getSlotsForFace(side);
        }

        return Constants.SLOTS_NONE;
    }

    @Override
    public final boolean canPlaceItemThroughFace(
            int slotIndex, ItemStack itemStack, Direction side) {
        return allowsAutomation()
                && getInternalInventory().canPlaceItemThroughFace(slotIndex, itemStack, side);
    }

    @Override
    public final boolean canTakeItemThroughFace(
            int slotIndex, ItemStack itemStack, Direction side) {
        return allowsAutomation()
                && getInternalInventory().canTakeItemThroughFace(slotIndex, itemStack, side);
    }

    @Override
    public final boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        return getInternalInventory().canSlotAccept(slotIndex, itemStack);
    }

    @Override
    public final boolean isLocked(int slotIndex) {
        return getInternalInventory().isLocked(slotIndex);
    }

    @Override
    public void clearContent() {
        getInternalInventory().clearContent();
        setChanged();
    }

    /* ILocatable */

    @Override
    public final Level getWorldObj() {
        return level;
    }

    /* IMultiblockComponent */

    @Nullable
    @Override
    public final GameProfile getOwner() {
        return owner;
    }

    public final void setOwner(GameProfile owner) {
        this.owner = owner;
    }
}