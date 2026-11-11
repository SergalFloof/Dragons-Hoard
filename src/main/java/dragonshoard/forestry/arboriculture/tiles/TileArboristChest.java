package dragonshoard.forestry.arboriculture.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.core.tiles.TileNaturalistChest;

public class TileArboristChest extends TileNaturalistChest {

    public TileArboristChest(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state, TreeManager.treeRoot);
    }
}
