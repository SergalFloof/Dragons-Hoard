package dragonshoard.arboretum.api.multiblock;

import dragonshoard.arboretum.api.core.INbtWritable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

/**
 * Multiblock logic implements the basic logic for IMultiblockComponent block entities.
 * Instances must come from MultiblockManager.logicFactory; most of the implementation is hidden.
 *
 * <p>IMultiblockComponent block entities must wire up the methods in the
 * "Updating and Synchronization" section. As a starting point, you can use
 * MultiblockTileEntityBase.
 */
public interface IMultiblockLogic extends INbtWritable {

    /**
     * @return True if this block is connected to a multiblock controller. False otherwise.
     */
    boolean isConnected();

    /**
     * @return The multiblock controller for this logic.
     */
    IMultiblockController getController();

    /* Updating and Synchronization */

    /**
     * Call when the block entity is validated.
     */
    void validate(Level level, IMultiblockComponent part);

    /**
     * Call when the block entity is invalidated.
     */
    void invalidate(Level level, IMultiblockComponent part);

    /**
     * Call when the block entity's chunk unloads.
     */
    void onChunkUnload(Level level, IMultiblockComponent part);

    /**
     * Writes data for client synchronization.
     * Use this when sending block entity update data.
     */
    void encodeDescriptionPacket(CompoundTag packetData);

    /**
     * Reads data for client synchronization.
     * Use this when receiving block entity update data.
     */
    void decodeDescriptionPacket(CompoundTag packetData);

    /**
     * Reads the logic's data from disk.
     */
    void readFromNBT(CompoundTag tag);

    /**
     * Writes the logic's data to disk.
     */
    @Override
    CompoundTag writeToNBT(CompoundTag tag);
}