
package dragonshoard.arboretum.botany.modules;

import java.util.Set;

import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.api.modules.IForestryModule;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.modules.BotanyModuleUIDs;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import net.minecraft.resources.ResourceLocation;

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
