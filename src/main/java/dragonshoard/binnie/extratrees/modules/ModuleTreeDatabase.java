
package dragonshoard.binnie.extratrees.modules;

import java.util.Set;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.recipes.ICarpenterManager;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.core.fluids.ManagerLiquid;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.items.ItemArboristDatabase;
import dragonshoard.binnie.extratrees.registration.ExtraTreesBlockRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import net.minecraftforge.fluids.FluidStack;

@ForestryModule(
        moduleID = ExtraTreesModuleUIDs.TREE_DATABASE,
        containerID = Constants.EXTRA_TREES_MOD_ID,
        name = "Database",
        unlocalizedDescription = "extratrees.module.database.tree"
)
public class ModuleTreeDatabase extends BlankForestryModule {

    public static Item itemDictionary;

    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return Set.of(
                new ResourceLocation(
                        Constants.EXTRA_TREES_MOD_ID,
                        ExtraTreesModuleUIDs.CORE
                )
        );
    }

    @Override
    public void registerItemsAndBlocks() {
        itemDictionary = ExtraTreesBlockRegistration.registerItem(
                "arborist_database",
                new ItemArboristDatabase()
        );

        ExtraTrees.proxy.registerItem(itemDictionary);

        // The old binnie_database OreDictionary registration
        // is replaced by the modern item tag.
    }

    @Override
    public void doInit() {
        ICarpenterManager carpenterManager =
                RecipeManagers.carpenterManager;

        FluidStack water =
                Binnie.LIQUID.getFluidStack(
                        ManagerLiquid.WATER,
                        2000
                );

        carpenterManager.addRecipe(
                100,
                water,
                ItemStack.EMPTY,
                new ItemStack(itemDictionary),
                "X#X",
                "YEY",
                "RDR",
                '#', Blocks.GLASS_PANE,
                'X', Items.GOLD_INGOT,
                'Y', "ingotCopper",
                'R', Items.REDSTONE,
                'D', Items.DIAMOND,
                'E', Items.EMERALD
        );
    }
}
