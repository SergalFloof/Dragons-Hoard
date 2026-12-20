package dragonshoard.arboretum.core.tiles;

import com.google.common.base.Preconditions;

import java.io.IOException;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.core.IErrorLogicSource;
import dragonshoard.arboretum.api.core.ILocatable;
import dragonshoard.arboretum.core.errors.ErrorLogic;
import dragonshoard.arboretum.core.gui.IGuiHandlerTile;
import dragonshoard.arboretum.core.inventory.FakeInventoryAdapter;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.core.network.IStreamable;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.packets.PacketTileStream;
import dragonshoard.arboretum.core.utils.NBTUtilForestry;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.core.util.TickHelper;
import dragonshoard.core.world.AdjacentBlockEntityCache;

public abstract class TileForestry extends BlockEntity
implements IStreamable, IErrorLogicSource, Container,
IFilterSlotDelegate, ITitled, ILocatable, IGuiHandlerTile {

	private final ErrorLogic errorHandler = new ErrorLogic();
	private final AdjacentBlockEntityCache tileCache = new AdjacentBlockEntityCache(this);

	private IInventoryAdapter inventory = FakeInventoryAdapter.instance();
	private final TickHelper tickHelper = new TickHelper();

	private boolean needsNetworkUpdate;
	private LazyOptional<IItemHandler> itemHandler = LazyOptional.empty();

	protected TileForestry(
			BlockEntityType<?> type,
			BlockPos pos,
			BlockState state) {
		super(type, pos, state);
	}

	protected AdjacentBlockEntityCache getTileCache() {
		return tileCache;
	}

	public void onNeighborTileChange(Level level, BlockPos pos, BlockPos neighbor) {
		tileCache.onNeighborChange();
	}

	@Override
	public void onLoad() {
		super.onLoad();
		tileCache.purge();
		refreshItemHandler();
	}

	@Override
	public void setRemoved() {
		super.setRemoved();
		tileCache.purge();
		itemHandler.invalidate();
	}

	private void refreshItemHandler() {
		itemHandler.invalidate();
		itemHandler = LazyOptional.of(() -> new InvWrapper(inventory));
	}

	// Ticking

	public static void serverTick(
			Level level,
			BlockPos pos,
			BlockState state,
			TileForestry tile) {
		tile.tick();
	}

	public static void clientTick(
			Level level,
			BlockPos pos,
			BlockState state,
			TileForestry tile) {
		tile.tick();
	}

	private void tick() {
		tickHelper.onTick();

		if (level != null) {
			if (level.isClientSide) {
				updateClientSide();
			} else {
				updateServerSide();
			}
		}

		if (needsNetworkUpdate) {
			needsNetworkUpdate = false;
			sendNetworkUpdate();
		}
	}

	protected void updateClientSide() {
	}

	protected void updateServerSide() {
	}

	protected final boolean updateOnInterval(int tickInterval) {
		return tickHelper.updateOnInterval(tickInterval);
	}

	// Saving and loading

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		inventory.writeToNBT(tag);
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		inventory.readFromNBT(tag);
	}

	@Override
	public CompoundTag getUpdateTag() {
		CompoundTag tag = super.getUpdateTag();
		return NBTUtilForestry.writeStreamableToNbt(this, tag);
	}

	@Nullable
	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public void handleUpdateTag(CompoundTag tag) {
		super.handleUpdateTag(tag);
		NBTUtilForestry.readStreamableFromNbt(this, tag);
	}

	@Override
	public void onDataPacket(
			Connection connection,
			ClientboundBlockEntityDataPacket packet) {
		CompoundTag tag = packet.getTag();
		if (tag != null) {
			handleUpdateTag(tag);
		}
	}

	protected final void sendNetworkUpdate() {
		if (level != null && !level.isClientSide) {
			NetworkUtil.sendNetworkPacket(
					new PacketTileStream(this),
					getBlockPos(),
					level);
		}
	}

	@Override
	public void writeData(PacketBufferForestry data) {
	}

	@Override
	public void readData(PacketBufferForestry data) {
	}

	public void onRemoval() {
	}

	public Level getWorldObj() {
		return level;
	}


	@Override
	public BlockPos getCoordinates() {
		return getBlockPos();
	}


	// Redstone

	protected boolean isRedstoneActivated() {
		return level != null && level.hasNeighborSignal(getBlockPos());
	}

	protected final void setNeedsNetworkUpdate() {
		needsNetworkUpdate = true;
	}

	@Override
	public final IErrorLogic getErrorLogic() {
		return errorHandler;
	}

	// Name

	@Override
	public String getUnlocalizedTitle() {
		return getBlockState().getBlock().getDescriptionId() + ".name";
	}

	// Inventory

	public IInventoryAdapter getInternalInventory() {
		return inventory;
	}

	protected final void setInternalInventory(IInventoryAdapter inv) {
		Preconditions.checkNotNull(inv);
		inventory = inv;
		refreshItemHandler();
	}

	@Override
	public int getContainerSize() {
		return inventory.getContainerSize();
	}

	@Override
	public boolean isEmpty() {
		return inventory.isEmpty();
	}

	@Override
	public ItemStack getItem(int slot) {
		return inventory.getItem(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack result = inventory.removeItem(slot, amount);
		if (!result.isEmpty()) {
			setChanged();
		}
		return result;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return inventory.removeItemNoUpdate(slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		inventory.setItem(slot, stack);
		setChanged();
	}

	@Override
	public int getMaxStackSize() {
		return inventory.getMaxStackSize();
	}

	@Override
	public void startOpen(Player player) {
		inventory.startOpen(player);
	}

	@Override
	public void stopOpen(Player player) {
		inventory.stopOpen(player);
	}

	@Override
	public boolean stillValid(Player player) {
		return level != null
				&& !isRemoved()
				&& level.getBlockEntity(getBlockPos()) == this
				&& player.distanceToSqr(
						getBlockPos().getX() + 0.5D,
						getBlockPos().getY() + 0.5D,
						getBlockPos().getZ() + 0.5D) <= 64.0D;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return inventory.canPlaceItem(slot, stack);
	}

	@Override
	public void clearContent() {
		inventory.clearContent();
		setChanged();
	}

	@Override
	public void setChanged() {
		super.setChanged();
	}

	@Override
	public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
		return inventory.canSlotAccept(slotIndex, itemStack);
	}

	@Override
	public boolean isLocked(int slotIndex) {
		return inventory.isLocked(slotIndex);
	}

	// Capabilities

	@Override
	public <T> LazyOptional<T> getCapability(
			Capability<T> capability,
			@Nullable Direction side) {
		if (capability == ForgeCapabilities.ITEM_HANDLER) {
			if (side == null) {
				return itemHandler.cast();
			}

			return LazyOptional.of(
					() -> (IItemHandler) new SidedInvWrapper(inventory, side))
					.cast();
		}

		return super.getCapability(capability, side);
	}

	@Override
	public void invalidateCaps() {
		super.invalidateCaps();
		itemHandler.invalidate();
	}
}