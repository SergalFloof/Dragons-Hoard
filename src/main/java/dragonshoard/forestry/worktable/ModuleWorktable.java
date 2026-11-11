
package dragonshoard.forestry.worktable;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.network.IPacketRegistry;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.worktable.blocks.BlockRegistryWorktable;
import dragonshoard.forestry.worktable.network.PacketRegistryWorktable;

@ForestryModule(
        containerID = Constants.MOD_ID,
        moduleID = ForestryModuleUids.WORKTABLE,
        name = "Worktable",
        author = "Nedelosk",
        url = Constants.URL,
        unlocalizedDescription = "for.module.worktable.description"
)
public class ModuleWorktable extends BlankForestryModule {

    @Nullable
    private static BlockRegistryWorktable blocks;

    public static BlockRegistryWorktable getBlocks() {
        return Preconditions.checkNotNull(blocks);
    }

    @Override
    public void registerItemsAndBlocks() {
        // Worktable block and item are registered through BlockRegistration.
    }

    public static void initializeRegistries() {
        blocks = new BlockRegistryWorktable();
    }

    @Override
    public IPacketRegistry getPacketRegistry() {
        return new PacketRegistryWorktable();
    }

    @Override
    public void doInit() {
        getBlocks().worktable.init();
    }
}
