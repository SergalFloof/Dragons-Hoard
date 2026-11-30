
package dragonshoard.forestry.cultivation;

import com.google.common.collect.ImmutableSet;

import java.util.Set;

import net.minecraft.resources.ResourceLocation;

import dragonshoard.forestry.api.modules.ForestryModule;

import dragonshoard.forestry.core.config.Constants;

import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;

@ForestryModule(
        containerID = Constants.MOD_ID,
        moduleID = ForestryModuleUids.CULTIVATION,
        name = "Cultivation",
        author = "Nedelosk",
        url = Constants.URL,
        unlocalizedDescription = "for.module.cultivation.description"
)
public class ModuleCultivation extends BlankForestryModule {

    public static void initializeRegistries() {
        // Legacy single-block cultivation machines are temporarily disabled.
    }

    @Override
    public void registerItemsAndBlocks() {
        // Cultivation blocks and items are registered through
        // BlockRegistration and ItemRegistration.
    }

    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return ImmutableSet.of(
                new ResourceLocation(Constants.ASSETS, ForestryModuleUids.CORE),
                new ResourceLocation(Constants.ASSETS, ForestryModuleUids.FARMING)
        );
    }

    @Override
    public void doInit() {
        // Legacy single-block cultivation machines are temporarily disabled.
    }

    @Override
    public void registerRecipes() {
        // Recipes for the disabled single-block cultivation machines are omitted.
    }
}
