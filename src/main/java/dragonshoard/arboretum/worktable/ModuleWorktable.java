
package dragonshoard.arboretum.worktable;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.network.IPacketRegistry;
import dragonshoard.arboretum.modules.BlankForestryModule;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.registration.LegacyRecipeRegistry;
import dragonshoard.arboretum.worktable.blocks.BlockRegistryWorktable;
import dragonshoard.arboretum.worktable.network.PacketRegistryWorktable;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@ForestryModule(
        containerID = Constants.ASSETS,
        moduleID = ForestryModuleUids.WORKTABLE,
        name = "Worktable",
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
    public void registerRecipes() {
        LegacyRecipeRegistry.addShaped(
                "worktable",
                new ItemStack(getBlocks().worktable),
                "B", "W", "C",
                'B', Items.BOOK,
                'W', "craftingTableWood",
                'C', "chestWood"
        );
    }

    @Override
    public void doInit() {
        getBlocks().worktable.init();
    }
}
