package dragonshoard.misc.block;

import dragonshoard.misc.tile.TileChunkLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class BlockChunkLoader extends BaseEntityBlock {

    public BlockChunkLoader() {
        super(
                BlockBehaviour.Properties.of()
                        .strength(2.0F)
                        .sound(SoundType.METAL)
        );
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileChunkLoader(pos, state);
    }
}