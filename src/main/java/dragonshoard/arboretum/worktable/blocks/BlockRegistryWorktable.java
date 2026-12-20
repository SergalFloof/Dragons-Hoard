
package dragonshoard.arboretum.worktable.blocks;

import dragonshoard.arboretum.core.blocks.BlockRegistry;
import dragonshoard.arboretum.registration.BlockRegistration;

public class BlockRegistryWorktable extends BlockRegistry {

    public final BlockWorktable worktable;

    public BlockRegistryWorktable() {
        worktable = BlockRegistration.WORKTABLE.get();
    }
}
