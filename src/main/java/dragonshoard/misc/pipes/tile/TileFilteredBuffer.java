package dragonshoard.misc.pipes.tile;

import dragonshoard.api.core.EnumPipePart;
import dragonshoard.core.tile.TileBC_Neptune;
import dragonshoard.core.tile.item.ItemHandlerFiltered;
import dragonshoard.core.tile.item.ItemHandlerManager.EnumAccess;
import dragonshoard.core.tile.item.ItemHandlerSimple;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileFilteredBuffer extends TileBC_Neptune {
    public final ItemHandlerSimple invFilter;
    public final ItemHandlerFiltered invMain;

    public TileFilteredBuffer(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);

        invFilter = itemManager.addInvHandler(
                "filter", 9, EnumAccess.PHANTOM
        );
        invFilter.setLimitedInsertor(1);

        invMain = new ItemHandlerFiltered(invFilter, false);

        itemManager.addInvHandler(
                "main", invMain, EnumAccess.BOTH, EnumPipePart.VALUES
        );
    }
}
