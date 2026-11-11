
package dragonshoard.forestry.farming.logic.crops;

import java.util.Iterator;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.network.packets.PacketFXSignal;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.core.utils.NetworkUtil;

public class CropDestroy extends Crop {

    protected final BlockState blockState;

    @Nullable
    protected final BlockState replantState;

    protected final ItemStack germling;

    public CropDestroy(Level level, BlockState blockState, BlockPos position) {
        this(level, blockState, position, null, ItemStack.EMPTY);
    }

    public CropDestroy(
            Level level,
            BlockState blockState,
            BlockPos position,
            @Nullable BlockState replantState) {
        this(level, blockState, position, replantState, ItemStack.EMPTY);
    }

    public CropDestroy(
            Level level,
            BlockState blockState,
            BlockPos position,
            @Nullable BlockState replantState,
            ItemStack germling) {
        super(level, position);
        this.blockState = blockState;
        this.replantState = replantState;
        this.germling = germling;
    }

    @Override
    protected boolean isCrop(Level level, BlockPos pos) {
        return level.getBlockState(pos).equals(blockState);
    }

    @Override
    protected NonNullList<ItemStack> harvestBlock(Level level, BlockPos pos) {
        NonNullList<ItemStack> harvested = NonNullList.create();

        if (!(level instanceof ServerLevel serverLevel)) {
            return harvested;
        }

        Block block = blockState.getBlock();

        harvested.addAll(Block.getDrops(
                blockState,
                serverLevel,
                pos,
                level.getBlockEntity(pos),
                null,
                ItemStack.EMPTY
        ));

        boolean removedSeed = germling.isEmpty();

        Iterator<ItemStack> dropIterator = harvested.iterator();

        while (dropIterator.hasNext()) {
            ItemStack next = dropIterator.next();

            if (!removedSeed && ItemStackUtil.isIdenticalItem(next, germling)) {
                next.shrink(1);

                if (next.isEmpty()) {
                    dropIterator.remove();
                }

                removedSeed = true;
            }
        }

        PacketFXSignal packet = new PacketFXSignal(
                PacketFXSignal.VisualFXType.BLOCK_BREAK,
                PacketFXSignal.SoundFXType.BLOCK_BREAK,
                pos,
                blockState
        );

        NetworkUtil.sendNetworkPacket(packet, pos, level);

        if (replantState != null) {
            level.setBlock(
                    pos,
                    replantState,
                    Constants.FLAG_BLOCK_SYNC
            );
        } else {
            level.removeBlock(pos, false);
        }

        return harvested;
    }

    @Override
    public String toString() {
        return String.format(
                "CropDestroy [ position: [ %s ]; block: %s ]",
                position,
                blockState
        );
    }
}
