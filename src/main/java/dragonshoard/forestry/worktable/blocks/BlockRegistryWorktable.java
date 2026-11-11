
package dragonshoard.forestry.worktable.blocks;

import dragonshoard.forestry.core.blocks.BlockRegistry;
import dragonshoard.forestry.registration.BlockRegistration;

public class BlockRegistryWorktable extends BlockRegistry {

    public final BlockWorktable worktable;

    public BlockRegistryWorktable() {
        worktable = BlockRegistration.WORKTABLE.get();
    }
}
