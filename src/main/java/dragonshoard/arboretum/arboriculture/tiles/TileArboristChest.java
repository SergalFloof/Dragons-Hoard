package dragonshoard.arboretum.arboriculture.tiles;

import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.core.tiles.TileNaturalistChest;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileArboristChest extends TileNaturalistChest {

    public TileArboristChest(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state, TreeManager.treeRoot);
    }
}
