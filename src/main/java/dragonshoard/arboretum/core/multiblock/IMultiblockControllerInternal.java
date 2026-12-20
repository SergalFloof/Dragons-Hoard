package dragonshoard.arboretum.core.multiblock;

import java.util.Set;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.IErrorLogicSource;
import dragonshoard.arboretum.api.core.INbtReadable;
import dragonshoard.arboretum.api.core.INbtWritable;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.api.multiblock.IMultiblockController;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.owner.IOwnedTile;
import dragonshoard.arboretum.core.tiles.IClimatised;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

// Internal implementation of IMultiblockController.
public interface IMultiblockControllerInternal extends
        IMultiblockController,
        INbtWritable,
        INbtReadable,
        IOwnedTile,
        IErrorLogicSource,
        IClimatised,
        IStreamableGui {

    /**
     * Attach a new part to this machine.
     *
     * @param part The part to add.
     */
    void attachBlock(IMultiblockComponent part);

    /**
     * Detach a block from this machine. This is generally called when a
     * tile entity is released, such as during block destruction.
     *
     * @param part The part to detach.
     * @param chunkUnloading True if detaching due to chunk unloading.
     */
    void detachBlock(IMultiblockComponent part, boolean chunkUnloading);

    /**
     * Check whether the machine is whole and assemble or disassemble it
     * when its state changes.
     */
    void checkIfMachineIsWhole();

    /**
     * Assimilate another controller, acquiring all of its blocks.
     *
     * @param other The controller to merge into this one.
     */
    void assimilate(IMultiblockControllerInternal other);

    /**
     * Tear down this controller because another controller is consuming it.
     *
     * @param otherController The controller consuming this controller.
     */
    void _onAssimilated(IMultiblockControllerInternal otherController);

    /**
     * Called after this controller has been assimilated into another.
     *
     * @param assimilator The controller that assimilated this controller.
     */
    void onAssimilated(IMultiblockControllerInternal assimilator);

    /**
     * Update the multiblock entity and run its game logic when assembled.
     */
    void updateMultiblockEntity();

    /**
     * @return The reference coordinate, with the lowest x, y, then z.
     */
    @Nullable
    BlockPos getReferenceCoord();

    /**
     * Recalculate the minimum and maximum coordinates from connected parts.
     */
    void recalculateMinMaxCoords();

    /**
     * Write multiblock data to the save delegate's description packet.
     *
     * @param data A fresh compound tag to write data into.
     */
    void formatDescriptionPacket(CompoundTag data);

    /**
     * Read multiblock data from a description packet.
     *
     * @param data The compound tag containing the data.
     */
    void decodeDescriptionPacket(CompoundTag data);

    Level getWorldObj();

    /**
     * @return True if this controller has no associated blocks.
     */
    boolean isEmpty();

    /**
     * Determine whether this controller should consume another adjacent
     * controller of the same multiblock type.
     *
     * @param otherController The other controller.
     * @return True if this controller should consume the other controller.
     */
    boolean shouldConsume(IMultiblockControllerInternal otherController);

    String getPartsListString();

    /**
     * @return An unlocalized string identifying the multiblock type.
     */
    String getUnlocalizedType();

    /**
     * Remove parts that are dead or no longer exist in the world.
     */
    void auditParts();

    /**
     * Find parts that are no longer physically connected to the reference
     * coordinate and remove them from the controller.
     *
     * @return The disconnected parts.
     */
    Set<IMultiblockComponent> checkForDisconnections();

    /**
     * Detach all parts and return those that still have valid tile entities.
     *
     * @return The parts that still have valid tile entities.
     */
    Set<IMultiblockComponent> detachAllBlocks();
}
