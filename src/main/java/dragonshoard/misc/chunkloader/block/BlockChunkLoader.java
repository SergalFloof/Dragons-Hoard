
package dragonshoard.misc.chunkloader.block;

import dragonshoard.misc.chunkloader.Owner;
import dragonshoard.misc.chunkloader.data.Loader;
import dragonshoard.misc.chunkloader.data.WorldLoaderList;
import dragonshoard.misc.chunkloader.menu.ChunkLoaderMenus;
import dragonshoard.misc.chunkloader.tile.TileChunkLoader;
import dragonshoard.misc.chunkloader.menu.ChunkLoaderMenu;
import dragonshoard.registry.BlockEntitieReg;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

public class BlockChunkLoader extends BaseEntityBlock {

    public BlockChunkLoader() {
    	super(BlockBehaviour.Properties.of()
    	        .strength(2.0F)
    	        .sound(SoundType.METAL)
    	        .pushReaction(PushReaction.BLOCK));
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
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        if (!(level.getBlockEntity(pos) instanceof TileChunkLoader tile)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(
                    serverPlayer,
                    new SimpleMenuProvider(
                            (containerId, inventory, menuPlayer) ->
                                    new ChunkLoaderMenu(
                                            ChunkLoaderMenus.CHUNK_LOADER.get(),
                                            containerId,
                                            inventory,
                                            tile
                                    ),
                            Component.translatable(
                                    state.getBlock().getDescriptionId()
                            )
                    ),
                    buffer -> buffer.writeBlockPos(pos)
            );
        }

        return InteractionResult.CONSUME;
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
    
    @Override
    public void onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean isMoving
    ) {
        if (!state.is(newState.getBlock())
                && level instanceof ServerLevel serverLevel
                && level.getBlockEntity(pos) instanceof TileChunkLoader tile) {

            Loader loader = tile.getLoader();

            if (loader != null && loader.isAdded()) {
                WorldLoaderList.get(serverLevel)
                        .delayRemoveLoader(serverLevel, loader);
            }

            ItemStack fuel = tile.getFuelInventory().getStackInSlot(0);

            if (!fuel.isEmpty()) {
                Containers.dropItemStack(
                        level,
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5,
                        fuel
                );

                tile.getFuelInventory().setStackInSlot(0, ItemStack.EMPTY);
            }
        }

        super.onRemove(state, level, pos, newState, isMoving);
    }
    
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
