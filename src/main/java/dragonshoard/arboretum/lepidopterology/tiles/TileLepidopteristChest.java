package dragonshoard.arboretum.lepidopterology.tiles;

import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.core.tiles.TileNaturalistChest;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileLepidopteristChest extends TileNaturalistChest {

    public TileLepidopteristChest(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state, ButterflyManager.butterflyRoot);
    }
}
