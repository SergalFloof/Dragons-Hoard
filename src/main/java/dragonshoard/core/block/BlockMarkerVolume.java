
package dragonshoard.core.block;

import dragonshoard.core.tile.TileMarkerVolume;
import dragonshoard.registry.BlockEntityReg;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class BlockMarkerVolume extends BlockMarkerBase {

    public BlockMarkerVolume(Properties properties, String id) {
        super(properties, id);
    }

    @Override
    public void onPlace(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState oldState,
            boolean isMoving
    ) {
        super.onPlace(state, level, pos, oldState, isMoving);
        checkSignalState(level, pos);
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighborBlock,
            BlockPos neighborPos,
            boolean isMoving
    ) {
        super.neighborChanged(
                state, level, pos, neighborBlock, neighborPos, isMoving
        );

        checkSignalState(level, pos);
    }

    private static void checkSignalState(Level level, BlockPos pos) {
        if (level.isClientSide) {
            return;
        }

        if (level.getBlockEntity(pos) instanceof TileMarkerVolume volume) {
            boolean powered = level.hasNeighborSignal(pos);

            if (volume.isShowingSignals() != powered) {
                volume.switchSignals();
            }
        }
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
        if (!level.isClientSide) {
            if (level.getBlockEntity(pos) instanceof TileMarkerVolume volume) {
                volume.onManualConnectionAttempt(player);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected TileMarkerVolume createTileEntity(
            BlockPos pos,
            BlockState state
    ) {
        return new TileMarkerVolume(
                BlockEntityReg.MARKER_VOLUME.get(),
                pos,
                state
        );
    }
}
