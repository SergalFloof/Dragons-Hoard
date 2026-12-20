
package dragonshoard.arboretum.storage;

import java.util.Set;

import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.api.recipes.RecipeManagers;
import dragonshoard.arboretum.api.storage.StorageManager;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.modules.BlankForestryModule;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.modules.ModuleHelper;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.fluids.FluidStack;

@ForestryModule(
        moduleID = ForestryModuleUids.CRATE,
        containerID = Constants.ASSETS,
        name = "Crate",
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
        		        Constants.ASSETS,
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
