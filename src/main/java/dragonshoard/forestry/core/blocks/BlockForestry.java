package dragonshoard.forestry.core.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.authlib.GameProfile;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.core.owner.IOwnedTile;
import dragonshoard.forestry.core.owner.IOwnerHandler;
import dragonshoard.forestry.core.tiles.TileForestry;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.core.utils.Log;

public abstract class BlockForestry extends BaseEntityBlock
        implements IItemModelRegister {

    protected BlockForestry(BlockBehaviour.Properties properties) {
        super(properties.strength(1.5F));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            LivingEntity placer,
            ItemStack stack) {

        super.setPlacedBy(level, pos, state, placer, stack);

        if (level.isClientSide || !(placer instanceof Player player)) {
            return;
        }

        TileUtil.actOnTile(level, pos, IOwnedTile.class, tile -> {
            IOwnerHandler ownerHandler = tile.getOwnerHandler();
            GameProfile gameProfile = player.getGameProfile();
            ownerHandler.setOwner(gameProfile);
        });
    }

    @Override
    @javax.annotation.Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        return (tickLevel, pos, blockState, blockEntity) -> {
            if (blockEntity instanceof TileForestry forestryTile) {
                if (tickLevel.isClientSide) {
                    TileForestry.clientTick(
                            tickLevel,
                            pos,
                            blockState,
                            forestryTile
                    );
                } else {
                    TileForestry.serverTick(
                            tickLevel,
                            pos,
                            blockState,
                            forestryTile
                    );
                }
            }
        };
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighborBlock,
            BlockPos neighborPos,
            boolean movedByPiston) {

        super.neighborChanged(
                state, level, pos, neighborBlock, neighborPos, movedByPiston);

        try {
            TileUtil.actOnTile(
                    level,
                    pos,
                    TileForestry.class,
                    tile -> tile.onNeighborTileChange(level, pos, neighborPos));
        } catch (StackOverflowError error) {
            Log.error("Stack Overflow Error in Blockdragonshoard.forestry.neighborChanged()", error);
            throw error;
        }
    }
}