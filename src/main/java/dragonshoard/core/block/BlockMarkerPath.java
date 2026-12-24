
package dragonshoard.core.block;

import dragonshoard.core.tile.TileMarkerPath;
import dragonshoard.core.util.PermissionUtil;
import dragonshoard.registry.BlockEntityReg;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class BlockMarkerPath extends BlockMarkerBase {

    public BlockMarkerPath(Properties properties, String id) {
        super(properties, id);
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
            if (level.getBlockEntity(pos) instanceof TileMarkerPath marker) {
                if (PermissionUtil.hasPermission(
                        PermissionUtil.PERM_EDIT,
                        player,
                        marker.getPermBlock()
                )) {
                    marker.reverseDirection();
                }
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected TileMarkerPath createTileEntity(
            BlockPos pos,
            BlockState state
    ) {
        return new TileMarkerPath(
                BlockEntityReg.MARKER_PATH.get(),
                pos,
                state
        );
    }
}
