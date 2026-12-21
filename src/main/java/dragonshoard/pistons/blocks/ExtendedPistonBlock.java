package dragonshoard.pistons.blocks;

import dragonshoard.pistons.util.MultiPistonBlockEntity;
import dragonshoard.pistons.util.PistonMovePlan;
import dragonshoard.pistons.util.PistonMovePlan.PushedBlock;
import dragonshoard.registry.BlockReg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;

import java.util.List;

public class ExtendedPistonBlock extends PistonBaseBlock {

	protected final boolean sticky;
	protected final int maxReach;
	private boolean suppressingUpdates;

	public ExtendedPistonBlock(boolean sticky, int maxReach) {
		super(sticky, Properties.of()
				.strength(0.5F)
				.pushReaction(PushReaction.BLOCK));

		this.sticky = sticky;
		this.maxReach = Math.max(1, maxReach);

		registerDefaultState(defaultBlockState()
				.setValue(FACING, Direction.NORTH)
				.setValue(EXTENDED, false));
	}

	public boolean isSticky() {
		return sticky;
	}

	public int getMaxReach() {
		return maxReach;
	}

	public int getMaxPushLimit() {
		return 12;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		BlockState current = level.getBlockState(pos);
		if (!level.isClientSide && current.getBlock() == this) {
			evaluateRedstone(level, pos, current);
		}
	}

	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
		// Handled by setPlacedBy and neighborChanged
	}

	@Override
	public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
		return true;
	}

	@Override
	public void neighborChanged(
			BlockState state,
			Level level,
			BlockPos pos,
			Block neighborBlock,
			BlockPos neighborPos,
			boolean movedByPiston) {

		if (!level.isClientSide && !suppressingUpdates) {
			evaluateRedstone(level, pos, state);
		}
	}

	@Override
	public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		super.playerWillDestroy(level, pos, state, player);
		if (level.isClientSide) {
			return;
		}

		Direction facing = state.getValue(FACING);
		clearArmBlocks(level, pos, facing, maxReach + getMaxPushLimit());
	}

	public void evaluateRedstone(Level level, BlockPos pos, BlockState state) {
		if (level.isClientSide || suppressingUpdates) {
			return;
		}

		Direction facing = state.getValue(FACING);
		boolean powered = hasRedstoneSignal(level, pos, facing);
		boolean extended = state.getValue(EXTENDED);

		if (powered) {
			PistonMovePlan plan = PistonMovePlan.computeExtendPlan(
					level, pos, facing, getMaxReach(), getMaxPushLimit());

			if (plan.targetReach() > 0) {
				int currentReach = measureCurrentReach(level, pos, facing);
				if (plan.targetReach() > currentReach) {
					performExtension(level, pos, state, facing, currentReach, plan);
				}
			}
		} else if (extended) {
			int currentReach = measureCurrentReach(level, pos, facing);
			if (currentReach > 0) {
				performRetraction(level, pos, state, facing, currentReach);
			} else {
				level.setBlock(pos, state.setValue(EXTENDED, false), Block.UPDATE_ALL);
			}
		}
	}

	protected boolean hasRedstoneSignal(Level level, BlockPos pos, Direction facing) {
		for (Direction dir : Direction.values()) {
			if (dir != facing && level.hasSignal(pos.relative(dir), dir)) {
				return true;
			}
		}

		if (level.hasSignal(pos, Direction.DOWN)) {
			return true;
		}

		BlockPos above = pos.above();
		for (Direction dir : Direction.values()) {
			if (dir != Direction.DOWN && level.hasSignal(above.relative(dir), dir)) {
				return true;
			}
		}

		return false;
	}

	public int measureCurrentReach(Level level, BlockPos pos, Direction facing) {
		int reach = 0;
		BlockPos cursor = pos.relative(facing);
		int limit = getMaxReach() + getMaxPushLimit();

		while (reach != limit && level.isInWorldBounds(cursor)) {
			BlockState state = level.getBlockState(cursor);
			if (PistonMovePlan.isAlignedArm(state, facing)) {
				reach++;
				cursor = cursor.relative(facing);
				continue;
			}
			if (level.getBlockEntity(cursor) instanceof MultiPistonBlockEntity moving
					&& PistonMovePlan.isAlignedArm(moving.getStoredState(), facing)) {
				reach++;
				cursor = cursor.relative(facing);
				continue;
			}
			break;
		}

		return reach;
	}

	protected void performExtension(
			Level level,
			BlockPos basePos,
			BlockState baseState,
			Direction facing,
			int currentReach,
			PistonMovePlan plan) {

		suppressingUpdates = true;
		try {
			int targetReach = plan.targetReach();
			int additionalReach = targetReach - currentReach;
			if (additionalReach <= 0) {
				return;
			}

			BlockPos startOrigin = currentReach == 0 ? basePos : basePos.relative(facing, currentReach);

			if (currentReach > 0) {
				level.setBlock(
						startOrigin,
						BlockReg.PISTON_ROD.get().defaultBlockState().setValue(PistonRod.FACING, facing),
						Block.UPDATE_ALL
						);
			}

			onBeforeExtend(level, basePos, facing, targetReach, plan.pushedBlocks());
			spawnMovingBlocks(level, facing, plan.pushedBlocks(), true);

			BlockPos headDest = basePos.relative(facing, targetReach);
			BlockState headState = BlockReg.PISTON_EXTENSION.get().defaultBlockState()
					.setValue(PistonExtension.FACING, facing)
					.setValue(PistonExtension.STICKY, sticky);

			spawnMovingEntity(level, headDest, headState, facing, true, true, additionalReach);

			level.setBlock(basePos, baseState.setValue(EXTENDED, true), Block.UPDATE_ALL);
			level.playSound(null, basePos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS,
					0.5F, level.random.nextFloat() * 0.25F + 0.6F);
		} finally {
			suppressingUpdates = false;
		}
	}

	protected void performRetraction(
			Level level,
			BlockPos basePos,
			BlockState baseState,
			Direction facing,
			int currentReach) {

		suppressingUpdates = true;
		try {
			clearArmBlocks(level, basePos, facing, currentReach);

			if (sticky) {
				pullStickyBlocks(level, basePos, facing, currentReach);
			}

			BlockState retractedBase = baseState.setValue(EXTENDED, false);
			spawnMovingEntity(level, basePos, retractedBase, facing, false, true, currentReach);

			level.playSound(null, basePos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS,
					0.5F, level.random.nextFloat() * 0.25F + 0.6F);
		} finally {
			suppressingUpdates = false;
		}
	}

	protected void pullStickyBlocks(Level level, BlockPos basePos, Direction facing, int currentReach) {
		BlockPos grabPos = basePos.relative(facing, currentReach + 1);
		if (!level.isInWorldBounds(grabPos)) {
			return;
		}

		BlockState grabbedState = level.getBlockState(grabPos);
		if (PistonMovePlan.isPassable(grabbedState)
				|| !PistonMovePlan.canPushBlock(level, grabPos, grabbedState)) {
			return;
		}

		level.removeBlock(grabPos, false);
		BlockPos destPos = basePos.relative(facing);
		spawnMovingEntity(level, destPos, grabbedState, facing, false, false, currentReach);
	}

	protected void onBeforeExtend(
			Level level,
			BlockPos basePos,
			Direction facing,
			int targetReach,
			List<PushedBlock> pushedBlocks) {
		// Hook for subclasses such as GravitationalPiston or SuperPiston
	}

	protected void spawnMovingBlocks(
			Level level,
			Direction facing,
			List<PushedBlock> moves,
			boolean extending) {

		// Remove source blocks from farthest to nearest before placing MovingBlocks
		for (int i = moves.size() - 1; i >= 0; i--) {
			PushedBlock move = moves.get(i);
			BlockState current = level.getBlockState(move.origin());
			if (!current.isAir() && current.canBeReplaced()) {
				Block.dropResources(current, level, move.origin());
			}
			level.removeBlock(move.origin(), false);
		}

		for (PushedBlock move : moves) {
			BlockPos dest = move.origin().relative(facing, move.travelDistance());
			spawnMovingEntity(level, dest, move.state(), facing, extending, false, move.travelDistance());
		}
	}
	protected void spawnMovingEntity(
			Level level,
			BlockPos dest,
			BlockState storedState,
			Direction facing,
			boolean extending,
			boolean isHeadCarrier,
			int distance) {
		level.setBlock(dest, BlockReg.MOVING_BLOCK.get().defaultBlockState(), Block.UPDATE_ALL);
		if (level.getBlockEntity(dest) instanceof MultiPistonBlockEntity moving) {
			moving.initMovement(storedState, facing, extending, isHeadCarrier, distance);
		}
	}
	protected void clearArmBlocks(Level level, BlockPos basePos, Direction facing, int maxSteps) {
		BlockPos cursor = basePos.relative(facing);
		for (int i = 0; i != maxSteps && level.isInWorldBounds(cursor); i++) {
			BlockState state = level.getBlockState(cursor);
			if (state.getBlock() instanceof PistonRod && state.getValue(PistonRod.FACING) == facing) {
				level.removeBlock(cursor, false);
				cursor = cursor.relative(facing);
				continue;
			}
			if (state.getBlock() instanceof PistonExtension && state.getValue(PistonExtension.FACING) == facing) {
				level.removeBlock(cursor, false);
			}
			break;
		}
	}
}