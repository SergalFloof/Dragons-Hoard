package dragonshoard.arboretum.core.blocks;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockCore extends BlockBase<BlockTypeCoreTesr> {

    public BlockCore(BlockTypeCoreTesr blockType) {
        super(
                blockType,
                BlockBehaviour.Properties.of()
                        .strength(5.0F, 6.0F)
                        .sound(SoundType.METAL)
                        .noOcclusion()
        );
    }
}
