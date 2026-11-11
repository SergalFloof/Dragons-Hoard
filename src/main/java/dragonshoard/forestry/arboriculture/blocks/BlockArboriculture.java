
package dragonshoard.forestry.arboriculture.blocks;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import dragonshoard.forestry.core.blocks.BlockBase;

public class BlockArboriculture extends BlockBase<BlockTypeArboricultureTesr> {

    public BlockArboriculture(BlockTypeArboricultureTesr type) {
        super(type, BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
            .requiresCorrectToolForDrops());
    }
}
