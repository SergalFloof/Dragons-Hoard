package dragonshoard.arboretum.worktable.blocks;

import dragonshoard.arboretum.core.blocks.BlockBase;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockWorktable extends BlockBase<BlockTypeWorktable> {

    public BlockWorktable(BlockTypeWorktable worktable) {
        super(
                worktable,
                BlockBehaviour.Properties.of()
                        .strength(5.0F, 6.0F)
                        .sound(SoundType.METAL)
                        .requiresCorrectToolForDrops()
        );
    }
}