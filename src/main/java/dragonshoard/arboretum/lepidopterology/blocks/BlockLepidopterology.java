
package dragonshoard.arboretum.lepidopterology.blocks;

import dragonshoard.arboretum.core.blocks.BlockBase;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class BlockLepidopterology extends BlockBase<BlockTypeLepidopterologyTesr> {

    public BlockLepidopterology(BlockTypeLepidopterologyTesr type) {
        super(
                type,
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.WOOD)
                        .strength(2.0F)
                        .sound(net.minecraft.world.level.block.SoundType.WOOD)
        );
    }
}
