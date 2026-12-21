package dragonshoard.misc.tile;

import dragonshoard.registry.BlockEntitieReg;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TileChunkLoader extends BlockEntity {

    public TileChunkLoader(BlockPos pos, BlockState state) {
        super(BlockEntitieReg.CHUNK_LOADER.get(), pos, state);
    }
}