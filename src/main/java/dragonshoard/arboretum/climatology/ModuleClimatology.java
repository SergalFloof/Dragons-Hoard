
package dragonshoard.arboretum.climatology;

import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.api.recipes.RecipeManagers;
import dragonshoard.arboretum.climatology.network.PacketRegistryClimatology;
import dragonshoard.arboretum.core.ModuleCore;
import dragonshoard.arboretum.core.circuits.EnumCircuitBoardType;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.items.EnumElectronTube;
import dragonshoard.arboretum.core.items.ItemRegistryCore;
import dragonshoard.arboretum.core.network.IPacketRegistry;
import dragonshoard.arboretum.core.recipes.RecipeUtil;
import dragonshoard.arboretum.core.utils.OreDictUtil;
import dragonshoard.arboretum.modules.BlankForestryModule;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.modules.ModuleHelper;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.fluids.FluidStack;

@ForestryModule(
        containerID = Constants.ASSETS,
        moduleID = ForestryModuleUids.CLIMATOLOGY,
        name = "Climatology",
        url = Constants.URL,
        unlocalizedDescription = "for.module.greenhouse.description"
)
public class ModuleClimatology extends BlankForestryModule {

    @Override
    public void registerRecipes() {
        ItemRegistryCore coreItems = ModuleCore.getItems();

        // Habitat Former
        RecipeUtil.addRecipe(
                "habitat_former",
                new ItemStack(BlockRegistration.HABITAT_FORMER.get()),
                "GRG",
                "TST",
                "BCB",
                'S', coreItems.sturdyCasing,
                'G', OreDictUtil.BLOCK_GLASS,
                'B', OreDictUtil.GEAR_BRONZE,
                'R', OreDictUtil.DUST_REDSTONE,
                'C', coreItems.circuitboards.get(EnumCircuitBoardType.BASIC),
                'T', coreItems.tubes.get(EnumElectronTube.IRON, 1)
        );

        // Habitat Screen
        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)) {
            RecipeManagers.carpenterManager.addRecipe(
                    100,
                    new FluidStack(Fluids.WATER, 2000),
                    ItemStack.EMPTY,
                    new ItemStack(ItemRegistration.HABITAT_SCREEN.get()),
                    "IPI",
                    "IPI",
                    "GDG",
                    'G', OreDictUtil.GEAR_BRONZE,
                    'P', OreDictUtil.PANE_GLASS,
                    'I', OreDictUtil.INGOT_BRONZE,
                    'D', OreDictUtil.GEM_DIAMOND
            );
        } else {
            RecipeUtil.addRecipe(
                    "habitat_screen",
                    new ItemStack(ItemRegistration.HABITAT_SCREEN.get()),
                    "IPI",
                    "IPI",
                    "GDG",
                    'G', OreDictUtil.GEAR_BRONZE,
                    'P', OreDictUtil.PANE_GLASS,
                    'I', OreDictUtil.INGOT_BRONZE,
                    'D', OreDictUtil.GEM_DIAMOND
            );
        }
    }

    @Override
    public IPacketRegistry getPacketRegistry() {
        return new PacketRegistryClimatology();
    }
}
