package dragonshoard.computers.shared.common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

public abstract class BlockGeneric extends Block implements EntityBlock
{
    protected BlockGeneric(BlockBehaviour.Properties properties)
    {
        super(properties);
    }

    protected abstract BlockState getDefaultBlockState(int damage, Direction placedSide);
    
    protected TileGeneric createTile(BlockState state)
    {
        throw new UnsupportedOperationException(
            "This block requires position-aware BlockEntity creation."
        );
    }
    
    protected boolean shouldRememberPlacementDirection(ItemStack stack)
    {
        return false;
    }

    protected TileGeneric createTile(int damage)
    {
        throw new UnsupportedOperationException(
            "Legacy damage-based BlockEntity creation is not supported."
        );
    }

    protected TileGeneric createTile(BlockPos pos, BlockState state)
    {
        return createTile(state);
    }

    @Override
    public final BlockState getStateForPlacement(BlockPlaceContext context)
    {
        BlockPos pos = context.getClickedPos().relative(
            context.getClickedFace()
        );

        Direction direction = context.getClickedFace();

        return getDefaultBlockState(
            context.getItemInHand(),
            direction
        );
    }

    protected BlockState getDefaultBlockState(
        ItemStack stack,
        Direction placedSide)
    {
        return getDefaultBlockState(
            stack.getDamageValue(),
            placedSide
        );
    }

    @Override
    public final BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return createTile(pos, state);
    }

    @Override
    public final List<ItemStack> getDrops(BlockState state, LootParams.Builder builder)
    {
        Entity entity = builder.getOptionalParameter(LootContextParams.THIS_ENTITY);

        // Player harvesting is handled by playerWillDestroy().
        if (entity instanceof Player)
        {
            return List.of();
        }

        List<ItemStack> drops = new ArrayList<>();
        BlockEntity tile = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);

        if (tile instanceof TileGeneric generic)
        {
            generic.getDroppedItems(drops, false);
        }

        return drops;
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        super.playerWillDestroy(level, pos, state, player);
    }

    public final void dropAllItems(Level level, BlockPos pos, boolean creative)
    {
        List<ItemStack> drops = new ArrayList<>();
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileGeneric generic)
        {
            generic.getDroppedItems(drops, creative);
        }

        for (ItemStack stack : drops)
        {
            dropItem(level, pos, stack);
        }
    }

    public final void dropItem(Level level, BlockPos pos, @Nonnull ItemStack stack)
    {
        if (!stack.isEmpty())
        {
            Containers.dropItemStack(
                level,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                stack
            );
        }
    }

    @Override
    public final void onRemove(
        BlockState state,
        Level level,
        BlockPos pos,
        BlockState newState,
        boolean isMoving)
    {
        if (!state.is(newState.getBlock()))
        {
            BlockEntity tile = level.getBlockEntity(pos);

            if (tile instanceof TileGeneric generic)
            {
                generic.destroy();
            }
        }

        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public ItemStack getCloneItemStack(
            BlockState state,
            HitResult target,
            BlockGetter level,
            BlockPos pos,
            Player player) {
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileGeneric generic)
        {
            ItemStack picked = generic.getPickedItem();
            return picked == null ? ItemStack.EMPTY : picked;
        }

        return ItemStack.EMPTY;
    }

    @Override
    public final InteractionResult use(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hit)
    {
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileGeneric generic)
        {
            boolean activated = generic.onActivate(
                player,
                hit.getDirection(),
                (float) hit.getLocation().x - pos.getX(),
                (float) hit.getLocation().y - pos.getY(),
                (float) hit.getLocation().z - pos.getZ()
            );

            if (activated)
            {
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }

        return InteractionResult.PASS;
    }

    @Override
    public final void neighborChanged(
        BlockState state,
        Level level,
        BlockPos pos,
        Block neighborBlock,
        BlockPos neighborPos,
        boolean movedByPiston)
    {
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileGeneric generic)
        {
            generic.onNeighbourChange();
        }
    }

    @Override
    public final void onNeighborChange(
        BlockState state,
        LevelReader level,
        BlockPos pos,
        BlockPos neighbor)
    {
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileGeneric generic)
        {
            generic.onNeighbourTileEntityChange(neighbor);
        }
    }

    public final boolean isFaceSturdy(
    	    BlockState state,
    	    BlockGetter level,
    	    BlockPos pos,
    	    Direction side)
    	{
    	    BlockEntity tile = level.getBlockEntity(pos);

    	    if (tile instanceof TileGeneric generic)
    	    {
    	        return generic.isSolidOnSide(side.ordinal());
    	    }

    	    return false;
    	}

    @Override
    public final float getExplosionResistance(
        BlockState state,
        BlockGetter level,
        BlockPos pos,
        Explosion explosion)
    {
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileGeneric generic && tile.getLevel() != null)
        {
            Entity exploder = explosion.getDirectSourceEntity();

            if (generic.isImmuneToExplosion(exploder))
            {
                return 2000.0f;
            }
        }

        return super.getExplosionResistance(state, level, pos, explosion);
    }

    @Override
    public final VoxelShape getShape(
        BlockState state,
        BlockGetter level,
        BlockPos pos,
        CollisionContext context)
    {
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileGeneric generic && tile.getLevel() != null)
        {
            return Shapes.create(generic.getBounds());
        }

        return Shapes.block();
    }
    
    protected VoxelShape getFallbackCollisionShape(
    	    BlockState state,
    	    BlockGetter level,
    	    BlockPos pos,
    	    CollisionContext context)
    	{
    	    return Shapes.block();
    	}

    @Override
    public final VoxelShape getCollisionShape(
        BlockState state,
        BlockGetter level,
        BlockPos pos,
        CollisionContext context)
    {
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileGeneric generic && tile.getLevel() != null)
        {
            List<AABB> collision = new ArrayList<>();
            generic.getCollisionBounds(collision);

            VoxelShape result = Shapes.empty();

            for (AABB bounds : collision)
            {
                result = Shapes.or(result, Shapes.create(bounds));
            }

            return result;
        }

        return getFallbackCollisionShape(
        	    state,
        	    level,
        	    pos,
        	    context
        	);
    }

    @Override
    public final boolean isSignalSource(BlockState state)
    {
        return true;
    }

    @Override
    public final int getSignal(
        BlockState state,
        BlockGetter level,
        BlockPos pos,
        Direction direction)
    {
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileGeneric generic && tile.getLevel() != null)
        {
            return generic.getRedstoneOutput(direction.getOpposite());
        }

        return 0;
    }

    @Override
    public final int getDirectSignal(
        BlockState state,
        BlockGetter level,
        BlockPos pos,
        Direction direction)
    {
        return getSignal(state, level, pos, direction);
    }

    public boolean getBundledRedstoneConnectivity(
        Level level,
        BlockPos pos,
        Direction side)
    {
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileGeneric generic)
        {
            return generic.getBundledRedstoneConnectivity(side);
        }

        return false;
    }

    public int getBundledRedstoneOutput(
        Level level,
        BlockPos pos,
        Direction side)
    {
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileGeneric generic && tile.getLevel() != null)
        {
            return generic.getBundledRedstoneOutput(side);
        }

        return 0;
    }

    @Override
    public final boolean triggerEvent(
        BlockState state,
        Level level,
        BlockPos pos,
        int eventID,
        int eventParameter)
    {
        if (level.isClientSide)
        {
            BlockEntity tile = level.getBlockEntity(pos);

            if (tile instanceof TileGeneric generic)
            {
                generic.onBlockEvent(eventID, eventParameter);
            }
        }

        return true;
    }
}