
package dragonshoard.arboretum.core.blocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockAshBrick extends Block {

    public BlockAshBrick() {
        super(BlockBehaviour.Properties.of()
                .mapColor(net.minecraft.world.level.material.MapColor.STONE)
                .strength(2.0F, 10.0F)
                .sound(SoundType.STONE));
    }

}
