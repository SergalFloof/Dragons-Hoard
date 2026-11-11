
package dragonshoard.forestry.climatology;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.fluids.FluidStack;

import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.recipes.RecipeManagers;

import dragonshoard.forestry.climatology.network.PacketRegistryClimatology;
import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.circuits.EnumCircuitBoardType;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.items.EnumElectronTube;
import dragonshoard.forestry.core.items.ItemRegistryCore;
import dragonshoard.forestry.core.network.IPacketRegistry;
import dragonshoard.forestry.core.recipes.RecipeUtil;
import dragonshoard.forestry.core.utils.OreDictUtil;

import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;

import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;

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
