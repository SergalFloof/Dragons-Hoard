
package dragonshoard.forestry.arboriculture.blocks;

import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.arboriculture.tiles.TileTreeContainer;
import dragonshoard.forestry.core.tiles.TileUtil;

public abstract class BlockTreeContainer extends Block implements EntityBlock {

    protected BlockTreeContainer(BlockBehaviour.Properties properties) {
        super(properties.randomTicks());
    }

    @Override
    public void randomTick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random) {

        if (random.nextFloat() > 0.1F) {
            return;
        }

        TileTreeContainer tile =
                TileUtil.getTile(level, pos, TileTreeContainer.class);

        if (tile == null || tile.isRemoved()) {
            return;
        }

        tile.onBlockTick(
                level,
                pos,
                state,
                new Random(random.nextLong())
        );
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public abstract BlockEntity newBlockEntity(
            BlockPos pos,
            BlockState state);
}
