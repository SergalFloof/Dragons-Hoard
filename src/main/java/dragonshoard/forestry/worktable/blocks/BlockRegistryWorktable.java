
package forestry.worktable.blocks;

import forestry.core.blocks.BlockRegistry;
import forestry.registration.BlockRegistration;

public class BlockRegistryWorktable extends BlockRegistry {

    public final BlockWorktable worktable;

    public BlockRegistryWorktable() {
        worktable = BlockRegistration.WORKTABLE.get();
    }
}
