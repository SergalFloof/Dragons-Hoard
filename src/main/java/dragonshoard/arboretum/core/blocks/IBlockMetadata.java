package dragonshoard.arboretum.core.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface IBlockMetadata {

    int getPlacedMeta(
        ItemStack itemStack,
        Level world,
        BlockPos pos,
        Direction facing
    );

    int getDroppedMeta(BlockState state, int tileMetadata);

    String getDisplayName(ItemStack itemStack);
}