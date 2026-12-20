
package dragonshoard.arboretum.farming.logic.crops;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.network.packets.PacketFXSignal;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class CropBasicGrowthCraft extends Crop {

    private final BlockState blockState;
    private final boolean isRice;
    private final boolean isGrape;

    public CropBasicGrowthCraft(
            Level level,
            BlockState blockState,
            BlockPos position,
            boolean isRice,
            boolean isGrape) {
        super(level, position);
        this.blockState = blockState;
        this.isRice = isRice;
        this.isGrape = isGrape;
    }

    @Override
    protected boolean isCrop(Level level, BlockPos pos) {
        return level.getBlockState(pos).equals(blockState);
    }

    @Override
    protected NonNullList<ItemStack> harvestBlock(Level level, BlockPos pos) {
        Block block = blockState.getBlock();
        NonNullList<ItemStack> harvest = NonNullList.create();

        Block.getDrops(
                blockState,
                (net.minecraft.server.level.ServerLevel) level,
                pos,
                level.getBlockEntity(pos),
                null,
                ItemStack.EMPTY
        ).forEach(harvest::add);

        if (harvest.size() > 1) {
            harvest.remove(0); // Hops have rope as their first drop.
        }

        PacketFXSignal packet = new PacketFXSignal(
                PacketFXSignal.VisualFXType.BLOCK_BREAK,
                PacketFXSignal.SoundFXType.BLOCK_BREAK,
                pos,
                blockState
        );

        NetworkUtil.sendNetworkPacket(packet, pos, level);

        if (isGrape) {
            level.removeBlock(pos, false);
        } else {
            level.setBlock(
                    pos,
                    block.defaultBlockState(),
                    Constants.FLAG_BLOCK_SYNC
            );
        }

        if (isRice) {
            // TODO: GrowthCraft's old metadata value 7 needs a modern state equivalent.
            // The correct state depends on the GrowthCraft block implementation.
        }

        return harvest;
    }

    @Override
    public String toString() {
        return String.format(
                "CropBasicGrowthCraft [ position: [ %s ]; block: %s ]",
                position,
                blockState
        );
    }
}
