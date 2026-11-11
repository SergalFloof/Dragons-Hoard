package forestry.lepidopterology.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import forestry.api.lepidopterology.ButterflyManager;
import forestry.core.tiles.TileNaturalistChest;

public class TileLepidopteristChest extends TileNaturalistChest {

    public TileLepidopteristChest(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state, ButterflyManager.butterflyRoot);
    }
}
