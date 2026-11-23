
package dragonshoard.binnie.extratrees.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityDrink extends BlockEntity {

    public TileEntityDrink(
            BlockEntityType<TileEntityDrink> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
    }
}
