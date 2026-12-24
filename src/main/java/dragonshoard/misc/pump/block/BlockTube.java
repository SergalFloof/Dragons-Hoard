
package dragonshoard.misc.pump.block;

import dragonshoard.misc.pump.tile.TileMiner;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockTube extends Block {

    private static final VoxelShape BOUNDING_BOX =
            Block.box(4, 0, 4, 12, 16, 12);

    public BlockTube() {
        super(BlockBehaviour.Properties.of()
                .strength(-1.0F)
                .noOcclusion());
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return BOUNDING_BOX;
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return BOUNDING_BOX;
    }

    @Override
    public float getDestroyProgress(
            BlockState state,
            Player player,
            BlockGetter level,
            BlockPos pos
    ) {
        BlockPos currentPos = pos.above();

        while (level.getBlockState(currentPos).getBlock() == this) {
            currentPos = currentPos.above();
        }

        if (level.getBlockEntity(currentPos) instanceof TileMiner) {
            return 0.0F;
        }

        return super.getDestroyProgress(state, player, level, pos);
    }
}
