package dragonshoard.forestry.botany.modules;

import dragonshoard.binnie.core.Constants;
import dragonshoard.binnie.core.modules.BlankModule;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;

@ForestryModule(moduleID = BotanyModuleUIDs.CORE, containerID = Constants.BOTANY_MOD_ID, name = "Core", coreModule = true)
public class ModuleCore extends BlankModule {

	public ModuleCore() {
		super("forestry", "core");
	}
}
