package dragonshoard.pistons.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.PushReaction;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.pistons.tileEntities.TileEntityMorePistons;
import dragonshoard.pistons.utility.PlacementDebugLog;

public class GenericPistonBlock extends PistonBaseBlock {

    protected final boolean sticky;
    protected final String texturePrefix;
    protected int length;

    private boolean ignoreUpdates;

    public GenericPistonBlock(
            boolean isSticky,
            String texturePrefix,
            int length,
            String name) {

        super(isSticky, Properties.of()
                .strength(0.5F)
                .pushReaction(PushReaction.BLOCK));

        this.sticky = isSticky;
        this.texturePrefix = texturePrefix;
        this.length = Math.max(1, length);

        registerDefaultState(defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(EXTENDED, false));
    }

    public GenericPistonBlock setLength(int length) {
        this.length = Math.max(1, length);
        return this;
    }

    public int getLength() {
        return length;
    }

    public boolean isSticky() {
        return sticky;
    }

    public int getMaxBlockMove() {
        return 12;
    }

    /**
     * Use the direction the placer is looking, matching Extended Pistons.
     * This naturally handles floor, ceiling, and wall placement across all
     * six directions without relying on the clicked face or player height.
     */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction nearestLooking = context.getNearestLookingDirection();
        Direction calculatedFacing = nearestLooking.getOpposite();
        LivingEntity player = context.getPlayer();

        PlacementDebugLog.write(
                "GET_STATE_FOR_PLACEMENT"
                + " block=" + this
                + " clickedFace=" + context.getClickedFace()
                + " nearestLooking=" + nearestLooking
                + " calculatedFacing=" + calculatedFacing
                + " player=" + (player == null ? "null" : player.getName().getString())
                + " playerPosition=" + (player == null ? "null" : player.position())
                + " playerYaw=" + (player == null ? "null" : player.getYRot())
                + " playerPitch=" + (player == null ? "null" : player.getXRot())
                + " horizontalDirection=" + (player == null ? "null" : player.getDirection())
        );

        return defaultBlockState().setValue(FACING, calculatedFacing);
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            LivingEntity placer,
            ItemStack stack) {

        BlockState placedState = level.getBlockState(pos);

        PlacementDebugLog.write(
                "SET_PLACED_BY"
                + " block=" + this
                + " position=" + pos
                + " logicalSide=" + (level.isClientSide ? "CLIENT" : "SERVER")
                + " methodStateFacing=" + (state.hasProperty(FACING) ? state.getValue(FACING) : "no-facing-property")
                + " worldStateBlock=" + placedState.getBlock()
                + " worldStateFacing=" + (placedState.hasProperty(FACING) ? placedState.getValue(FACING) : "no-facing-property")
                + " worldState=" + placedState
                + " placer=" + (placer == null ? "null" : placer.getName().getString())
                + " placerPosition=" + (placer == null ? "null" : placer.position())
                + " placerYaw=" + (placer == null ? "null" : placer.getYRot())
                + " placerPitch=" + (placer == null ? "null" : placer.getXRot())
                + " item=" + stack.getItem()
        );

        if (!level.isClientSide && placedState.getBlock() == this) {
            checkForMovement(level, pos, placedState);
        }
    }

    /**
     * Vanilla PistonBaseBlock#setPlacedBy queues its normal one-block piston
     * movement through a block event. Consume those events because this
     * block has a custom multi-block movement implementation. The legacy
     * placement-facing calculation has already been applied above.
     */
    @Override
    public boolean triggerEvent(
            BlockState state,
            Level level,
            BlockPos pos,
            int id,
            int param) {
        return true;
    }

    @Override
    public void playerWillDestroy(
            Level level,
            BlockPos pos,
            BlockState state,
            net.minecraft.world.entity.player.Player player) {

        super.playerWillDestroy(level, pos, state, player);

        if (level.isClientSide) {
            return;
        }

        Direction facing = state.getValue(FACING);
        BlockPos cursor = pos.relative(facing);

        // Removing the piston base also removes its attached rod chain and
        // terminal head. Internal piston movement does not call this hook.
        while (true) {
            BlockState connected = level.getBlockState(cursor);

            if (connected.getBlock() instanceof PistonRod
                    && connected.getValue(PistonRod.FACING) == facing) {
                level.removeBlock(cursor, false);
                cursor = cursor.relative(facing);
                continue;
            }

            if (connected.getBlock() instanceof PistonExtension
                    && connected.getValue(PistonExtension.FACING) == facing) {
                level.removeBlock(cursor, false);
            }

            break;
        }
    }

    @Override
    public void onPlace(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState oldState,
            boolean isMoving) {
        // The custom redstone state machine is started by setPlacedBy and
        // neighborChanged. Suppress PistonBaseBlock's vanilla movement check.
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighborBlock,
            BlockPos neighborPos,
            boolean movedByPiston) {

        // Do not call PistonBaseBlock#neighborChanged: it would also run
        // vanilla piston movement against this custom piston implementation.
        if (!level.isClientSide && !ignoreUpdates) {
            checkForMovement(level, pos, state);
        }
    }

    public void checkForMovement(
            Level level,
            BlockPos pos,
            BlockState state) {

        if (level.isClientSide || ignoreUpdates) {
            return;
        }

        Direction facing = state.getValue(FACING);
        boolean powered = isPowered(level, pos, facing);
        boolean extended = state.getValue(EXTENDED);

        int targetLength = getMaximalOpenedLength(
                level, pos, facing, getLengthInWorld(level, pos, facing));

        // Do not start a second movement while any part of the piston chain
        // is represented by a moving block entity.
        if (targetLength < 0) {
            return;
        }

        if (powered) {
            if (targetLength > 0) {
                movePiston(level, pos, state, targetLength, true);
            }
        } else if (extended) {
            int currentLength = getOpenedLength(level, pos, facing);

            if (currentLength > 0) {
                movePiston(level, pos, state, 0, false);
            } else {
                level.setBlock(
                        pos,
                        state.setValue(EXTENDED, false),
                        Block.UPDATE_ALL
                );
            }
        }
    }

    protected boolean isPowered(
            Level level,
            BlockPos pos,
            Direction facing) {

        // Direct side power, excluding the face occupied by the piston head.
        for (Direction direction : Direction.values()) {
            if (direction != facing
                    && level.hasSignal(pos.relative(direction), direction)) {
                return true;
            }
        }

        // The original piston also accepts power into its base and the
        // quasi-connectivity positions immediately above and beside it.
        if (level.hasSignal(pos, Direction.DOWN)
                || level.hasSignal(pos.above(2), Direction.UP)
                || level.hasSignal(pos.above().relative(Direction.NORTH), Direction.NORTH)
                || level.hasSignal(pos.above().relative(Direction.SOUTH), Direction.SOUTH)
                || level.hasSignal(pos.above().relative(Direction.WEST), Direction.WEST)
                || level.hasSignal(pos.above().relative(Direction.EAST), Direction.EAST)) {
            return true;
        }

        return false;
    }

    public int getLengthInWorld(
            Level level,
            BlockPos pos,
            Direction facing) {
        return length;
    }

    public int getMaximalOpenedLength(
            Level level,
            BlockPos pos,
            Direction facing,
            int maxLength) {

        int distance = 0;
        BlockPos cursor = pos;

        for (int i = 0; i < maxLength; i++) {
            cursor = cursor.relative(facing);

            if (cursor.getY() < level.getMinBuildHeight()
                    || cursor.getY() >= level.getMaxBuildHeight()) {
                break;
            }

            BlockState next = level.getBlockState(cursor);

            // A piston that is already moving cannot be extended through.
            if (next.is(dragonshoard.registry.BlockReg.MOVING_BLOCK.get())
                    || next.is(Blocks.MOVING_PISTON)) {
                return -1;
            }

            if (!isEmptyBlock(next, level, cursor)
                    && !isRodInOrientation(next, facing)) {

                distance += getMoveBlockOnDistance(
                        maxLength - i, level, cursor, facing, 1);

                break;
            }

            distance++;
        }

        return distance;
    }

    private int getMoveBlockOnDistance(
            int distance,
            Level level,
            BlockPos pos,
            Direction facing,
            int movedCount) {

        if (movedCount >= getMaxBlockMove()) {
            return 0;
        }

        BlockState state = level.getBlockState(pos);

        if (!isMovableBlock(state, level, pos)) {
            return 0;
        }

        int walking = 0;
        BlockPos cursor = pos;

        for (int i = 0; i < distance; i++) {
            cursor = cursor.relative(facing);

            if (cursor.getY() < level.getMinBuildHeight()
                    || cursor.getY() >= level.getMaxBuildHeight()) {
                break;
            }

            BlockState next = level.getBlockState(cursor);

            if (isEmptyBlock(next, level, cursor)) {
                walking++;
            } else {
                walking += getMoveBlockOnDistance(
                        distance - i,
                        level,
                        cursor,
                        facing,
                        movedCount + 1
                );
                break;
            }
        }

        return walking;
    }

    protected boolean isRodInOrientation(
            BlockState state,
            Direction facing) {

        // Piston rods use their own FACING property.
        if (state.getBlock() instanceof PistonRod) {
            return state.hasProperty(PistonRod.FACING)
                    && state.getValue(PistonRod.FACING) == facing;
        }

        // Extensions have a separate FACING property.
        if (state.getBlock() instanceof PistonExtension) {
            return state.hasProperty(PistonExtension.FACING)
                    && state.getValue(PistonExtension.FACING) == facing;
        }

        return false;
    }

    public static boolean isEmptyBlock(
            BlockState state,
            Level level,
            BlockPos pos) {

        return state.isAir()
                || state.canBeReplaced()
                || !state.getFluidState().isEmpty();
    }

    public boolean isMovableBlock(
            BlockState state,
            Level level,
            BlockPos pos) {

        Block block = state.getBlock();

        if (isEmptyBlock(state, level, pos)) {
            return true;
        }

        if (block instanceof GenericPistonBlock) {
            return !state.getValue(EXTENDED);
        }

        if (block == Blocks.PISTON || block == Blocks.STICKY_PISTON) {
            return !state.getValue(BlockStateProperties.EXTENDED);
        }

        return block != Blocks.OBSIDIAN
                && !state.is(Blocks.MOVING_PISTON)
                && !state.is(dragonshoard.registry.BlockReg.MOVING_BLOCK.get())
                && state.getPistonPushReaction() != PushReaction.BLOCK
                && !(block instanceof PistonRod)
                && !(block instanceof PistonExtension)
                && level.getBlockEntity(pos) == null
                && block.defaultDestroyTime() >= 0.0F;
    }

    public static boolean isPiston(Block block) {
        return block instanceof GenericPistonBlock
                || block == Blocks.PISTON
                || block == Blocks.STICKY_PISTON;
    }

    public int getOpenedLength(
            Level level,
            BlockPos pos,
            Direction facing) {

        int distance = 0;
        BlockPos cursor = pos.relative(facing);

        while (distance < getMaxBlockMove() + length
                && cursor.getY() >= level.getMinBuildHeight()
                && cursor.getY() < level.getMaxBuildHeight()) {

            BlockState state = level.getBlockState(cursor);

            if (state.getBlock() instanceof PistonRod
                    || state.getBlock() instanceof PistonExtension) {

                if (!isRodInOrientation(state, facing)) {
                    break;
                }

                distance++;
                cursor = cursor.relative(facing);
                continue;
            }

            BlockEntity blockEntity = level.getBlockEntity(cursor);

            if (blockEntity instanceof TileEntityMorePistons moving
                    && (moving.getStoredBlockState().getBlock()
                    instanceof PistonRod
                    || moving.getStoredBlockState().getBlock()
                    instanceof PistonExtension)
                    && moving.getOrientation() == facing) {

                distance++;
                cursor = cursor.relative(facing);
                continue;
            }

            break;
        }

        return distance;
    }

    protected void movePiston(
            Level level,
            BlockPos pos,
            BlockState baseState,
            int targetLength,
            boolean extending) {

        if (ignoreUpdates) {
            return;
        }

        ignoreUpdates = true;

        try {
            Direction facing = baseState.getValue(FACING);
            int currentLength = getOpenedLength(level, pos, facing);

            if (extending) {
                if (targetLength <= currentLength) {
                    if (targetLength > 0 && targetLength < currentLength) {
                        shorten(level, pos, facing, currentLength, targetLength);
                    }
                    return;
                }

                if (currentLength == 0) {
                    extend(level, pos, facing, targetLength);
                } else {
                    // Replace the old moving head with the first new rod,
                    // then continue the extension from that exact position.
                    BlockPos oldHeadPos = pos.relative(facing, currentLength);
                    level.setBlock(
                            oldHeadPos,
                            dragonshoard.registry.BlockReg.PISTON_ROD.get().defaultBlockState()
                                    .setValue(PistonRod.FACING, facing),
                            Block.UPDATE_ALL
                    );
                    extend(
                            level,
                            oldHeadPos,
                            facing,
                            targetLength - currentLength
                    );
                }

                level.setBlock(
                        pos,
                        baseState.setValue(EXTENDED, true),
                        Block.UPDATE_ALL
                );

                level.playSound(
                        null,
                        pos,
                        SoundEvents.PISTON_EXTEND,
                        SoundSource.BLOCKS,
                        0.5F,
                        level.random.nextFloat() * 0.25F + 0.6F
                );
            } else {
                if (currentLength > 0) {
                    retract(level, pos, baseState, facing, currentLength);
                } else {
                    level.setBlock(
                            pos,
                            baseState.setValue(EXTENDED, false),
                            Block.UPDATE_ALL
                    );
                }

                level.playSound(
                        null,
                        pos,
                        SoundEvents.PISTON_CONTRACT,
                        SoundSource.BLOCKS,
                        0.5F,
                        level.random.nextFloat() * 0.25F + 0.6F
                );
            }
        } finally {
            ignoreUpdates = false;
        }
    }

    /**
     * Shortens an already extended piston without retracting its base.
     * The old head travels back to the new endpoint while rods are removed
     * progressively behind it.
     */
    protected void shorten(
            Level level,
            BlockPos basePos,
            Direction facing,
            int currentLength,
            int targetLength) {

        int difference = currentLength - targetLength;
        if (difference <= 0 || targetLength <= 0) {
            return;
        }

        BlockPos oldHeadPos = basePos.relative(facing, currentLength);
        BlockPos newHeadPos = basePos.relative(facing, targetLength);

        level.removeBlock(oldHeadPos, false);
        level.setBlock(
                newHeadPos,
                dragonshoard.registry.BlockReg.MOVING_BLOCK.get().defaultBlockState(),
                Block.UPDATE_ALL
        );

        if (level.getBlockEntity(newHeadPos)
                instanceof TileEntityMorePistons moving) {
            moving.setMovementData(
            		dragonshoard.registry.BlockReg.PISTON_EXTENSION.get().defaultBlockState()
                            .setValue(PistonExtension.FACING, facing)
                            .setValue(PistonExtension.STICKY, sticky),
                    facing,
                    false,
                    false,
                    difference,
                    true
            );
        }

        retractSticky(level, newHeadPos, facing, difference);
    }

    protected void retract(
            Level level,
            BlockPos pos,
            BlockState baseState,
            Direction facing,
            int currentLength) {

        if (currentLength <= 0) {
            return;
        }

        BlockPos headPos = pos.relative(facing, currentLength);
        level.removeBlock(headPos, false);

        BlockState movingState =
        		dragonshoard.registry.BlockReg.MOVING_BLOCK.get().defaultBlockState();

        level.setBlock(pos, movingState, Block.UPDATE_ALL);

        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof TileEntityMorePistons moving) {
            moving.setMovementData(
                    baseState.setValue(EXTENDED, false),
                    facing,
                    false,
                    true,
                    currentLength,
                    true
            );
        }

        retractSticky(level, pos, facing, currentLength);
    }

    protected void retractSticky(
            Level level,
            BlockPos movingPos,
            Direction facing,
            int currentLength) {

        if (!sticky || currentLength <= 0) {
            return;
        }

        BlockPos sourcePos = movingPos.relative(facing, currentLength + 1);
        BlockState sourceState = level.getBlockState(sourcePos);

        if (!isMovableBlock(sourceState, level, sourcePos)
                || isEmptyBlock(sourceState, level, sourcePos)) {
            return;
        }

        level.removeBlock(sourcePos, false);

        BlockPos destination = movingPos.relative(facing);

        level.setBlock(
                destination,
                dragonshoard.registry.BlockReg.MOVING_BLOCK.get().defaultBlockState(),
                Block.UPDATE_ALL
        );

        BlockEntity blockEntity = level.getBlockEntity(destination);

        if (blockEntity instanceof TileEntityMorePistons moving) {
            moving.setMovementData(
                    sourceState,
                    facing,
                    false,
                    false,
                    currentLength,
                    false
            );
        }
    }

    protected void dropMobilityFlag1(
            BlockState state,
            Level level,
            BlockPos pos) {

        if (!state.isAir() && state.canBeReplaced()) {
            Block.dropResources(state, level, pos);
            level.removeBlock(pos, false);
        }
    }

    protected static class EMoveInfosExtend {

        public BlockState state;
        public int move;
        public BlockPos pos;

        public EMoveInfosExtend(
                BlockState state,
                BlockPos pos,
                int move) {
            this.state = state;
            this.pos = pos;
            this.move = move;
        }
    }

    protected List<EMoveInfosExtend> listBlockExtend(
            Level level,
            BlockPos pos,
            Direction facing,
            int openedLength) {

        List<EMoveInfosExtend> infos = new ArrayList<>();
        int remaining = openedLength;
        BlockPos cursor = pos;

        for (int i = 0;
                i < openedLength + getMaxBlockMove() && remaining > 0;
                i++) {

            cursor = cursor.relative(facing);
            BlockState state = level.getBlockState(cursor);

            dropMobilityFlag1(state, level, cursor);

            if (isEmptyBlock(state, level, cursor)) {
                infos.add(new EMoveInfosExtend(
                        Blocks.AIR.defaultBlockState(),
                        cursor,
                        remaining
                ));

                remaining--;
                continue;
            }

            if (!isMovableBlock(state, level, cursor)) {
                break;
            }

            infos.add(new EMoveInfosExtend(state, cursor, remaining));
            level.removeBlock(cursor, false);
        }

        return infos;
    }

    protected void moveBlockExtend(
            List<EMoveInfosExtend> infos,
            Level level,
            BlockPos pos,
            Direction facing,
            int openedLength) {

        BlockPos cursor = pos.relative(facing, openedLength);

        for (EMoveInfosExtend info : infos) {
            if (info.state.isAir()) {
                continue;
            }

            cursor = cursor.relative(facing);

            level.setBlock(
                    cursor,
                    dragonshoard.registry.BlockReg.MOVING_BLOCK.get().defaultBlockState(),
                    Block.UPDATE_ALL
            );

            BlockEntity blockEntity = level.getBlockEntity(cursor);

            if (blockEntity instanceof TileEntityMorePistons moving) {
                moving.setMovementData(
                        info.state,
                        facing,
                        true,
                        false,
                        info.move,
                        false
                );
            }
        }

        BlockPos extensionPos = pos.relative(facing, openedLength);

        level.setBlock(
                extensionPos,
                dragonshoard.registry.BlockReg.MOVING_BLOCK.get().defaultBlockState(),
                Block.UPDATE_ALL
        );

        BlockEntity blockEntity = level.getBlockEntity(extensionPos);

        if (blockEntity instanceof TileEntityMorePistons moving) {
            moving.setMovementData(
            		dragonshoard.registry.BlockReg.PISTON_EXTENSION.get().defaultBlockState()
                            .setValue(PistonExtension.FACING, facing)
                            .setValue(PistonExtension.STICKY, sticky),
                    facing,
                    true,
                    false,
                    openedLength,
                    true
            );
        }
    }

    protected void extend(
            Level level,
            BlockPos pos,
            Direction facing,
            int openedLength) {

        List<EMoveInfosExtend> infos =
                listBlockExtend(level, pos, facing, openedLength);

        moveBlockExtend(infos, level, pos, facing, openedLength);
    }
}
