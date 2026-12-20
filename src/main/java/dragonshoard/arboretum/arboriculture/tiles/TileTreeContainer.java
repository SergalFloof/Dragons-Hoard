
package dragonshoard.arboretum.arboriculture.tiles;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.arboriculture.genetics.Tree;
import dragonshoard.arboretum.core.network.IStreamable;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.owner.IOwnedTile;
import dragonshoard.arboretum.core.owner.IOwnerHandler;
import dragonshoard.arboretum.core.owner.OwnerHandler;
import dragonshoard.arboretum.core.utils.NBTUtilForestry;

import javax.annotation.Nullable;

import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base block entity class for blocks that store tree genome information.
 *
 */
public abstract class TileTreeContainer extends BlockEntity
        implements IStreamable, IOwnedTile {

    @Nullable
    private ITree containedTree;

    private final OwnerHandler ownerHandler = new OwnerHandler();

    protected TileTreeContainer(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
    }

    /* SAVING & LOADING */

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        if (containedTree != null) {
            CompoundTag treeTag = new CompoundTag();
            containedTree.writeToNBT(treeTag);
            tag.put("ContainedTree", treeTag);
        }

        ownerHandler.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        if (tag.contains("ContainedTree", CompoundTag.TAG_COMPOUND)) {
            containedTree = new Tree(tag.getCompound("ContainedTree"));
        } else {
            containedTree = null;
        }

        ownerHandler.readFromNBT(tag);
    }

    /* NETWORKING */

    @Override
    public void writeData(PacketBufferForestry data) {
        ITree tree = getTree();
        data.writeUtf(tree == null ? "" : tree.getIdent());
    }

    @Override
    public void readData(PacketBufferForestry data) {
    	String speciesUID = data.readUtf();

        if (speciesUID.isEmpty()) {
            setTree(null);
            return;
        }

        setTree(getTree(speciesUID));
    }

    private static ITree getTree(String speciesUID) {
        IAllele[] treeTemplate = TreeManager.treeRoot.getTemplate(speciesUID);

        Preconditions.checkArgument(
                treeTemplate != null,
                "There is no tree template for speciesUID %s",
                speciesUID
        );

        return TreeManager.treeRoot.templateAsIndividual(treeTemplate);
    }

    /* CONTAINED TREE */

    public void setTree(@Nullable ITree tree) {
        this.containedTree = tree;

        if (level != null) {
            level.sendBlockUpdated(
                    getBlockPos(),
                    getBlockState(),
                    getBlockState(),
                    3
            );
        }

        setChanged();
    }

    @Nullable
    public ITree getTree() {
        return containedTree;
    }

    @Override
    public IOwnerHandler getOwnerHandler() {
        return ownerHandler;
    }

    /* UPDATING */

    /**
     * Leaves and saplings implement their block-tick logic here.
     */
    public abstract void onBlockTick(
            Level level,
            BlockPos pos,
            BlockState state,
            Random random
    );

    /* CLIENT SYNCHRONIZATION */

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        return NBTUtilForestry.writeStreamableToNbt(this, tag);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        super.handleUpdateTag(tag);
        NBTUtilForestry.readStreamableFromNbt(this, tag);
    }

    @Override
    public void onDataPacket(
            Connection connection,
            ClientboundBlockEntityDataPacket packet
    ) {
        CompoundTag tag = packet.getTag();

        if (tag != null) {
            handleUpdateTag(tag);
        }
    }
}
