
package dragonshoard.arboretum.arboriculture.blocks;

import dragonshoard.arboretum.core.blocks.BlockBase;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class BlockArboriculture extends BlockBase<BlockTypeArboricultureTesr> {

    public BlockArboriculture(BlockTypeArboricultureTesr type) {
        super(type, BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
            .requiresCorrectToolForDrops());
    }
}
