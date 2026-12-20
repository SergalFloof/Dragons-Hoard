
package dragonshoard.arboretum.farming.logic.crops;

import dragonshoard.arboretum.core.ModuleCore;
import dragonshoard.arboretum.core.blocks.BlockBogEarth;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.network.packets.PacketFXSignal;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class CropPeat extends Crop {

    public CropPeat(Level level, BlockPos position) {
        super(level, position);
    }

    @Override
    protected boolean isCrop(Level level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);

        if (!(blockState.getBlock() instanceof BlockBogEarth)) {
            return false;
        }

        BlockBogEarth.SoilType soilType =
                BlockBogEarth.getTypeFromState(blockState);

        return soilType == BlockBogEarth.SoilType.PEAT;
    }

    @Override
    protected NonNullList<ItemStack> harvestBlock(Level level, BlockPos pos) {
        NonNullList<ItemStack> drops = NonNullList.create();
        drops.add(ModuleCore.getItems().peat.getItemStack());

        BlockState blockState = level.getBlockState(pos);

        PacketFXSignal packet = new PacketFXSignal(
                PacketFXSignal.VisualFXType.BLOCK_BREAK,
                PacketFXSignal.SoundFXType.BLOCK_BREAK,
                pos,
                blockState
        );

        NetworkUtil.sendNetworkPacket(packet, pos, level);

        level.setBlock(
                pos,
                Blocks.DIRT.defaultBlockState(),
                Constants.FLAG_BLOCK_SYNC
        );

        return drops;
    }
}
