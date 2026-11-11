package dragonshoard.forestry.core.multiblock;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.multiblock.IMultiblockComponent;
import dragonshoard.forestry.api.multiblock.IMultiblockLogic;
import dragonshoard.forestry.core.utils.Log;

public abstract class MultiblockLogic<T extends IMultiblockControllerInternal> implements IMultiblockLogic {
	private final Class<T> controllerClass;
	private boolean visited;
	private boolean saveMultiblockData;
	@Nullable
	private CompoundTag cachedMultiblockData;
	@Nullable
	protected T controller;

	protected MultiblockLogic(Class<T> controllerClass) {
		this.controllerClass = controllerClass;
		this.controller = null;
		this.visited = false;
		this.saveMultiblockData = false;
		this.cachedMultiblockData = null;
	}

	public void setController(@Nullable IMultiblockControllerInternal controller) {
		if (controller == null) {
			this.controller = null;
		} else if (controllerClass.isAssignableFrom(controller.getClass())) {
			this.controller = controllerClass.cast(controller);
		}
	}

	public Class<T> getControllerClass() {
		return controllerClass;
	}

	@Override
	public abstract T getController();

	public abstract T createNewController(Level level);

	/**
	 * Called when a block entity is being validated by its chunk, before it has
	 * necessarily been added to the world's block entity cache. Avoid looking up
	 * this block entity from the world here, as that can cause recursive calls.
	 */
	@Override
	public void validate(Level level, IMultiblockComponent part) {
		MultiblockRegistry.onPartAdded(level, part);
	}

	/**
	 * Called when a block entity is removed by game actions, such as a player
	 * breaking the block or the block being changed into another block.
	 */
	@Override
	public final void invalidate(Level level, IMultiblockComponent part) {
		detachSelf(level, part, false);
	}

	/**
	 * Called when the chunk containing this block entity unloads.
	 */
	@Override
	public final void onChunkUnload(Level level, IMultiblockComponent part) {
		detachSelf(level, part, true);
	}

	/**
	 * Detaches this block from its controller, then removes it from the registry.
	 */
	protected void detachSelf(Level level, IMultiblockComponent part, boolean chunkUnloading) {
		if (this.controller != null) {
			this.controller.detachBlock(part, chunkUnloading);

			// detachBlock should call onDetached, but clear the reference defensively.
			this.controller = null;
		}

		MultiblockRegistry.onPartRemovedFromWorld(level, part);
	}

	@Override
	public void readFromNBT(CompoundTag data) {
		// The controller cannot be initialized yet, so cache its data until validate().
		if (data.contains("multiblockData")) {
			this.cachedMultiblockData = data.getCompound("multiblockData").copy();
		}
	}

	@Override
	public CompoundTag writeToNBT(CompoundTag data) {
		if (isMultiblockSaveDelegate() && this.controller != null) {
			CompoundTag multiblockData = new CompoundTag();
			this.controller.writeToNBT(multiblockData);
			data.put("multiblockData", multiblockData);
		}
		return data;
	}

	public final void assertDetached(IMultiblockComponent part) {
		if (this.controller != null) {
			BlockPos coords = part.getCoordinates();
			Log.info("[assert] Part @ (%d, %d, %d) should be detached already, but detected that it was not. This is not a fatal error, and will be repaired, but is unusual.", coords.getX(), coords.getY(), coords.getZ());
			this.controller = null;
		}
	}

	@Override
	public final boolean isConnected() {
		return controller != null;
	}

	public void becomeMultiblockSaveDelegate() {
		this.saveMultiblockData = true;
	}

	public void forfeitMultiblockSaveDelegate() {
		this.saveMultiblockData = false;
	}

	public final boolean isMultiblockSaveDelegate() {
		return this.saveMultiblockData;
	}

	public final void setUnvisited() {
		this.visited = false;
	}

	public final void setVisited() {
		this.visited = true;
	}

	public final boolean isVisited() {
		return this.visited;
	}

	public final boolean hasMultiblockSaveData() {
		return this.cachedMultiblockData != null;
	}

	@Nullable
	public final CompoundTag getMultiblockSaveData() {
		return this.cachedMultiblockData;
	}

	public final void onMultiblockDataAssimilated() {
		this.cachedMultiblockData = null;
	}

	/**
	 * Allows subclasses to add data to a block entity description packet.
	 */
	@Override
	public void encodeDescriptionPacket(CompoundTag packetData) {
		if (this.isMultiblockSaveDelegate() && controller != null) {
			CompoundTag tag = new CompoundTag();
			controller.formatDescriptionPacket(tag);
			packetData.put("multiblockData", tag);
		}
	}

	/**
	 * Reads multiblock data from a block entity description packet.
	 */
	@Override
	public void decodeDescriptionPacket(CompoundTag packetData) {
		if (packetData.contains("multiblockData")) {
			CompoundTag tag = packetData.getCompound("multiblockData").copy();
			if (controller != null) {
				controller.decodeDescriptionPacket(tag);
			} else {
				// This part hasn't been added to a machine yet, so cache the data.
				this.cachedMultiblockData = tag;
			}
		}
	}
}
