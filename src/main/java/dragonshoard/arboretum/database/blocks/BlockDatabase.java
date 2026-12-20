
package dragonshoard.arboretum.database.blocks;

import dragonshoard.arboretum.core.blocks.BlockBase;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockDatabase extends BlockBase<BlockTypeDatabase> {

    public BlockDatabase(BlockTypeDatabase blockType) {
        super(
            blockType,
            BlockBehaviour.Properties.of()
                .strength(5.0F, 6.0F)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops()
        );
    }
}
