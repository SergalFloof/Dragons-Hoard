
package dragonshoard.forestry.botany.modules;

import java.util.Set;

import net.minecraft.resources.ResourceLocation;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.modules.IForestryModule;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;

@ForestryModule(
        moduleID = BotanyModuleUIDs.CERAMIC,
        containerID = Constants.BOTANY_MOD_ID,
        name = "Ceramic",
        unlocalizedDescription = "botany.module.ceramic"
)
public class ModuleCeramic implements IForestryModule {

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
