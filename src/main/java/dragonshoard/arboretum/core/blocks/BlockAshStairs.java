
package dragonshoard.arboretum.core.blocks;

import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockAshStairs extends StairBlock  {

    public BlockAshStairs(BlockState modelState) {
        super(() -> modelState, BlockBehaviour.Properties.of()
                .strength(2.0F, 10.0F)
                .sound(net.minecraft.world.level.block.SoundType.STONE));
    }

    
}
