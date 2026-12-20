
package dragonshoard.arboretum.farming.logic.crops;

import dragonshoard.arboretum.core.network.packets.PacketFXSignal;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class CropChorusFlower extends Crop {

    private static final BlockState BLOCK_STATE =
            Blocks.CHORUS_FLOWER.defaultBlockState();

    public CropChorusFlower(Level level, BlockPos position) {
        super(level, position);
    }

    @Override
    protected boolean isCrop(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.CHORUS_FLOWER);
    }

    @Override
    protected NonNullList<ItemStack> harvestBlock(Level level, BlockPos pos) {
        NonNullList<ItemStack> harvested = NonNullList.create();
        harvested.add(new ItemStack(Blocks.CHORUS_FLOWER));

        PacketFXSignal packet = new PacketFXSignal(
                PacketFXSignal.VisualFXType.BLOCK_BREAK,
                PacketFXSignal.SoundFXType.BLOCK_BREAK,
                pos,
                BLOCK_STATE
        );

        NetworkUtil.sendNetworkPacket(packet, pos, level);

        level.removeBlock(pos, false);

        return harvested;
    }
}
