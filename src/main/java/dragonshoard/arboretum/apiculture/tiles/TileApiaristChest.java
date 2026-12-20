package dragonshoard.arboretum.apiculture.tiles;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.core.tiles.TileNaturalistChest;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileApiaristChest extends TileNaturalistChest {

    public TileApiaristChest(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state, BeeManager.beeRoot);
    }
}
