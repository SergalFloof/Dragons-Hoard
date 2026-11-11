package dragonshoard.forestry.worktable.blocks;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import dragonshoard.forestry.core.blocks.BlockBase;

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