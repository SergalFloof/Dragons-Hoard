
package dragonshoard.arboretum.botany.modules;

import java.util.Set;

import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.modules.BotanyModuleUIDs;
import dragonshoard.arboretum.modules.BlankForestryModule;
import net.minecraft.resources.ResourceLocation;

@ForestryModule(
        moduleID = BotanyModuleUIDs.CERAMIC,
        containerID = Constants.BOTANY_MOD_ID,
        name = "Ceramic",
        unlocalizedDescription = "botany.module.ceramic"
)
public class ModuleCeramic extends BlankForestryModule {

    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return Set.of(
                new ResourceLocation(
                        Constants.BOTANY_MOD_ID,
                        BotanyModuleUIDs.CORE
                )
        );
    }
}
