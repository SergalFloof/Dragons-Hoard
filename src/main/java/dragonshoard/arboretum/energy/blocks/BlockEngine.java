
package dragonshoard.arboretum.energy.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import dragonshoard.arboretum.core.blocks.BlockBase;
import dragonshoard.arboretum.core.tiles.TileEngine;
import dragonshoard.arboretum.energy.EnergyHelper;
import dragonshoard.arboretum.energy.EnergyManager;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class BlockEngine extends BlockBase<BlockTypeEngine> {

    private static final VoxelShape DOWN_SHAPE = Shapes.or(
            box(0, 8, 0, 16, 16, 16),
            box(4, 0, 4, 12, 8, 12)
    );

    private static final VoxelShape UP_SHAPE = Shapes.or(
            box(0, 0, 0, 16, 8, 16),
            box(4, 8, 4, 12, 16, 12)
    );

    private static final VoxelShape NORTH_SHAPE = Shapes.or(
            box(0, 0, 8, 16, 16, 16),
            box(4, 4, 0, 12, 12, 8)
    );

    private static final VoxelShape SOUTH_SHAPE = Shapes.or(
            box(0, 0, 0, 16, 16, 8),
            box(4, 4, 8, 12, 12, 16)
    );

    private static final VoxelShape WEST_SHAPE = Shapes.or(
            box(8, 0, 0, 16, 16, 16),
            box(0, 4, 4, 8, 12, 12)
    );

    private static final VoxelShape EAST_SHAPE = Shapes.or(
            box(0, 0, 0, 8, 16, 16),
            box(8, 4, 4, 16, 12, 12)
    );

    public BlockEngine(BlockTypeEngine blockType) {
        super(blockType);
    }

    private static VoxelShape getEngineShape(Direction direction) {
        return switch (direction) {
            case DOWN -> DOWN_SHAPE;
            case UP -> UP_SHAPE;
            case NORTH -> NORTH_SHAPE;
            case SOUTH -> SOUTH_SHAPE;
            case WEST -> WEST_SHAPE;
            case EAST -> EAST_SHAPE;
        };
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            net.minecraft.world.phys.shapes.CollisionContext context) {

        return getEngineShape(state.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            net.minecraft.world.phys.shapes.CollisionContext context) {

        return getEngineShape(state.getValue(FACING));
    }

    private static boolean isOrientedAtEnergyReceiver(
            Level level,
            BlockPos pos,
            Direction orientation) {

        BlockPos offsetPos = pos.relative(orientation);

        var tile = CoreBlockEntityUtil.getTile(level, offsetPos);

        return EnergyHelper.isEnergyReceiverOrEngine(
                orientation.getOpposite(),
                tile
        );
    }

    private static Direction findEnergyReceiver(
            Level level,
            BlockPos pos,
            Direction currentFacing) {

        Direction[] directions = Direction.values();

        for (int i = 1; i <= directions.length; i++) {
            Direction orientation =
                    directions[(currentFacing.ordinal() + i) % directions.length];

            if (isOrientedAtEnergyReceiver(level, pos, orientation)) {
                return orientation;
            }
        }

        return currentFacing;
    }

    @Override
    protected Direction getPlacementRotation(
            Player player,
            Level level,
            BlockPos pos,
            Direction side) {

        Direction orientation = side.getOpposite();

        if (isOrientedAtEnergyReceiver(level, pos, orientation)) {
            return orientation;
        }

        return findEnergyReceiver(level, pos, orientation);
    }

    public boolean isFaceSturdy(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction side) {
        return state.getValue(FACING).getOpposite() == side;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(
            BlockState state,
            Level level,
            BlockPos pos) {

        TileEngine tileEngine =
        		CoreBlockEntityUtil.getTile(level, pos, TileEngine.class);

        if (tileEngine != null) {
            EnergyManager energyManager = tileEngine.getEnergyManager();
            return energyManager.calculateRedstone();
        }

        return 0;
    }
}
