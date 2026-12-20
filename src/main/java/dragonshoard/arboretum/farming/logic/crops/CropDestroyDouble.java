
package dragonshoard.arboretum.farming.logic.crops;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.network.packets.PacketFXSignal;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CropDestroyDouble extends Crop {

    protected final BlockState blockState;
    protected final BlockState blockStateUp;

    @Nullable
    protected final BlockState replantState;

    public CropDestroyDouble(
            Level level,
            BlockState blockState,
            BlockState blockStateUp,
            BlockPos position,
            @Nullable BlockState replantState) {
        super(level, position);
        this.blockState = blockState;
        this.blockStateUp = blockStateUp;
        this.replantState = replantState;
    }

    @Override
    protected boolean isCrop(Level level, BlockPos pos) {
        return level.getBlockState(pos).equals(blockState);
    }

    @Override
    protected NonNullList<ItemStack> harvestBlock(Level level, BlockPos pos) {
        NonNullList<ItemStack> harvested = NonNullList.create();

        if (level.isClientSide) {
            return harvested;
        }

        harvested.addAll(
                net.minecraft.world.level.block.Block.getDrops(
                        blockState,
                        (net.minecraft.server.level.ServerLevel) level,
                        pos,
                        level.getBlockEntity(pos),
                        null,
                        ItemStack.EMPTY
                )
        );

        BlockPos upperPos = pos.above();

        harvested.addAll(
                net.minecraft.world.level.block.Block.getDrops(
                        blockStateUp,
                        (net.minecraft.server.level.ServerLevel) level,
                        upperPos,
                        level.getBlockEntity(upperPos),
                        null,
                        ItemStack.EMPTY
                )
        );

        PacketFXSignal packet = new PacketFXSignal(
                PacketFXSignal.VisualFXType.BLOCK_BREAK,
                PacketFXSignal.SoundFXType.BLOCK_BREAK,
                pos,
                blockState
        );

        NetworkUtil.sendNetworkPacket(packet, pos, level);

        level.removeBlock(upperPos, false);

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
                "CropDestroyDouble [ position: [ %s ]; block: %s ]",
                position,
                blockState
        );
    }
}
