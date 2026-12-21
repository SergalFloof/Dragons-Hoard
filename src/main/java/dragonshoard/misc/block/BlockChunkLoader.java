package dragonshoard.misc.block;

import dragonshoard.misc.chunkloader.Owner;
import dragonshoard.misc.tile.TileChunkLoader;
import dragonshoard.registry.BlockEntitieReg;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class BlockChunkLoader extends BaseEntityBlock {

    public BlockChunkLoader() {
        super(BlockBehaviour.Properties.of()
                .strength(2.0F)
                .sound(SoundType.METAL));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileChunkLoader(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        if (level.isClientSide) {
            return null;
        }

        return createTickerHelper(
                type,
                BlockEntitieReg.CHUNK_LOADER.get(),
                TileChunkLoader::serverTick
        );
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            LivingEntity placer,
            ItemStack stack
    ) {
        super.setPlacedBy(level, pos, state, placer, stack);

        if (level.isClientSide) {
            return;
        }

        if (!(level.getBlockEntity(pos) instanceof TileChunkLoader tile)) {
            return;
        }

        String owner = placer instanceof ServerPlayer player
                ? Owner.getPlayerOwnerString(player.getGameProfile())
                : Owner.NON_PLAYER_STRING;

        tile.onPlaced(owner);
    }
}