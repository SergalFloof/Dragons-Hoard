package dragonshoard.misc.quarry.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockQuarryFrame extends Block {

    public BlockQuarryFrame() {
        super(
                BlockBehaviour.Properties.of()
                        .strength(2.0F, 6.0F)
                        .requiresCorrectToolForDrops()
        );
    }
}