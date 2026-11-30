
package dragonshoard.forestry.sorting;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.network.IPacketRegistry;
import dragonshoard.forestry.core.recipes.RecipeUtil;
import dragonshoard.forestry.core.utils.OreDictUtil;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.sorting.network.PacketRegistrySorting;

@ForestryModule(
        containerID = Constants.ASSETS,
        moduleID = ForestryModuleUids.SORTING,
        name = "Sorting",
        author = "Nedelosk",
        url = Constants.URL,
        unlocalizedDescription = "for.module.sorting.description"
)
public class ModuleSorting extends BlankForestryModule {

    @Override
    public IPacketRegistry getPacketRegistry() {
        return new PacketRegistrySorting();
    }

    @Override
    public void setupAPI() {
        AlleleManager.filterRegistry = new FilterRegistry();
    }

    @Override
    public void disabledSetupAPI() {
        AlleleManager.filterRegistry = new DummyFilterRegistry();
    }

    @Override
    public void preInit() {
        DefaultFilterRuleType.init();
    }

    @Override
    public void registerRecipes() {
        ItemStack geneticFilter =
                new ItemStack(BlockRegistration.GENETIC_FILTER.get(), 2);

        if (ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
            RecipeUtil.addRecipe(
                    "genetic_filter_api",
                    geneticFilter.copy(),
                    "WDW",
                    "PGP",
                    "BDB",
                    'D', OreDictUtil.GEM_DIAMOND,
                    'W', OreDictUtil.PLANK_WOOD,
                    'G', OreDictUtil.BLOCK_GLASS,
                    'B', OreDictUtil.GEAR_BRONZE,
                    'P', ItemRegistration.PROPOLIS.get()
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.ARBORICULTURE)) {
            RecipeUtil.addRecipe(
                    "genetic_filter_arb",
                    geneticFilter.copy(),
                    "WDW",
                    "FGF",
                    "BDB",
                    'D', OreDictUtil.GEM_DIAMOND,
                    'W', OreDictUtil.PLANK_WOOD,
                    'G', OreDictUtil.BLOCK_GLASS,
                    'B', OreDictUtil.GEAR_BRONZE,
                    'F', OreDictUtil.FRUIT_FORESTRY
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.LEPIDOPTEROLOGY)) {
            RecipeUtil.addRecipe(
                    "genetic_filter_lep",
                    geneticFilter.copy(),
                    "WDW",
                    "FGF",
                    "BDB",
                    'D', OreDictUtil.GEM_DIAMOND,
                    'W', OreDictUtil.PLANK_WOOD,
                    'G', OreDictUtil.BLOCK_GLASS,
                    'B', OreDictUtil.GEAR_BRONZE,
                    'F', ItemRegistration.CATERPILLAR_GE.get()
            );
        }
    }

    @Override
    public void doInit() {
        ((FilterRegistry) AlleleManager.filterRegistry).init();
    }
}
