
package dragonshoard.forestry.botany.modules;

import java.util.Set;

import net.minecraft.resources.ResourceLocation;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.modules.IForestryModule;

@ForestryModule(
        moduleID = BotanyModuleUIDs.CORE,
        containerID = Constants.BOTANY_MOD_ID,
        name = "Core",
        coreModule = true
)
public class ModuleCore implements IForestryModule {

    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return Set.of(
                new ResourceLocation(
                        Constants.ASSETS,
                        ForestryModuleUids.CORE
                )
        );
    }
}
