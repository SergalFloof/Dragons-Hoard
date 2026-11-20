
package dragonshoard.forestry.botany.modules;

import dragonshoard.binnie.core.Constants;
import dragonshoard.binnie.core.modules.BlankModule;
import dragonshoard.binnie.core.modules.BotanyModuleUIDs;
import dragonshoard.forestry.api.modules.ForestryModule;

@ForestryModule(
        moduleID = BotanyModuleUIDs.CERAMIC,
        containerID = Constants.BOTANY_MOD_ID,
        name = "Ceramic",
        unlocalizedDescription = "botany.module.ceramic"
)
public class ModuleCeramic extends BlankModule {

    public ModuleCeramic() {
        super(Constants.BOTANY_MOD_ID, BotanyModuleUIDs.CORE);
    }
}
