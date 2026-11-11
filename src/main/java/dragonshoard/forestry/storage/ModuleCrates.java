
package dragonshoard.forestry.storage;

import java.util.Set;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.fluids.FluidStack;

import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.api.storage.StorageManager;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;
import dragonshoard.forestry.registration.ItemRegistration;

@ForestryModule(
        moduleID = ForestryModuleUids.CRATE,
        containerID = Constants.MOD_ID,
        name = "Crate",
        author = "SirSengir",
        url = Constants.URL,
        unlocalizedDescription = "for.module.crates.description"
)
public class ModuleCrates extends BlankForestryModule {

    @Override
    public void setupAPI() {
        StorageManager.crateRegistry = new CrateRegistry();
    }

    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return Set.of(
                new ResourceLocation(
                        Constants.MOD_ID,
                        ForestryModuleUids.CORE
                )
        );
    }

    @Override
    public void registerRecipes() {
        if (!ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)) {
            return;
        }

        RecipeManagers.carpenterManager.addRecipe(
                20,
                new FluidStack(Fluids.WATER, 1000),
                ItemStack.EMPTY,
                new ItemStack(ItemRegistration.CRATE.get(), 24),
                " # ",
                "# #",
                " # ",
                '#', "logWood"
        );
    }
}
