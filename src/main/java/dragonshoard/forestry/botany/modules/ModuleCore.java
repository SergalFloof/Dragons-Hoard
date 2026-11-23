
package dragonshoard.forestry.botany.modules;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.modules.IForestryModule;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;

@ForestryModule(
        moduleID = BotanyModuleUIDs.CORE,
        containerID = Constants.BOTANY_MOD_ID,
        name = "Core",
        coreModule = true
)
public class ModuleCore implements IForestryModule {
}
