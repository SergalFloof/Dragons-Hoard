package dragonshoard.arboretum.api.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class MultiblockTileEntityBase<T extends IMultiblockLogic>
        extends BlockEntity implements IMultiblockComponent {

    private final T multiblockLogic;

    protected MultiblockTileEntityBase(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            T multiblockLogic) {
        super(type, pos, state);
        this.multiblockLogic = multiblockLogic;
    }

    @Override
    public BlockPos getCoordinates() {
        return getBlockPos();
    }

    @Override
    public T getMultiblockLogic() {
        return multiblockLogic;
    }

    @Override
    public abstract void onMachineAssembled(
            IMultiblockController multiblockController,
            BlockPos minCoord,
            BlockPos maxCoord);

    @Override
    public abstract void onMachineBroken();

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        multiblockLogic.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        multiblockLogic.readFromNBT(tag);
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        if (level != null) {
            multiblockLogic.validate(level, this);
        }
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (level != null) {
            multiblockLogic.onChunkUnload(level, this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null) {
            multiblockLogic.invalidate(level, this);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        multiblockLogic.encodeDescriptionPacket(tag);
        encodeDescriptionPacket(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        super.handleUpdateTag(tag);
        multiblockLogic.decodeDescriptionPacket(tag);
        decodeDescriptionPacket(tag);
    }

    /**
     * Writes tile-entity-specific data for client synchronization.
     */
    protected void encodeDescriptionPacket(CompoundTag packetData) {
    }

    /**
     * Reads tile-entity-specific data for client synchronization.
     */
    protected void decodeDescriptionPacket(CompoundTag packetData) {
    }
}