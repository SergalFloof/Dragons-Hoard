
package forestry.climatology;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.fluids.FluidStack;

import forestry.api.modules.ForestryModule;
import forestry.api.recipes.RecipeManagers;

import forestry.climatology.network.PacketRegistryClimatology;
import forestry.core.ModuleCore;
import forestry.core.circuits.EnumCircuitBoardType;
import forestry.core.config.Constants;
import forestry.core.items.EnumElectronTube;
import forestry.core.items.ItemRegistryCore;
import forestry.core.network.IPacketRegistry;
import forestry.core.recipes.RecipeUtil;
import forestry.core.utils.OreDictUtil;

import forestry.modules.BlankForestryModule;
import forestry.modules.ForestryModuleUids;
import forestry.modules.ModuleHelper;

import forestry.registration.BlockRegistration;
import forestry.registration.ItemRegistration;

@ForestryModule(
        containerID = Constants.MOD_ID,
        moduleID = ForestryModuleUids.CLIMATOLOGY,
        name = "Climatology",
        author = "Nedelosk",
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
