
package dragonshoard.forestry.botany.modules;

import java.util.Set;

import net.minecraft.resources.ResourceLocation;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.api.modules.IForestryModule;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;

// Ceramic module discovery is disabled. The source is retained for a
// possible future reimplementation, but no ceramic module is loaded.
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
