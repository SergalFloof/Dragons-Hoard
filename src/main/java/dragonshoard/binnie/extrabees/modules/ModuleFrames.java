
package dragonshoard.binnie.extrabees.modules;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.binnie.extrabees.ExtraBees;
import dragonshoard.binnie.extrabees.items.types.EnumHiveFrame;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.modules.IForestryModule;

@ForestryModule(
    moduleID = ExtraBeesModuleUIDs.FRAMES,
    containerID = Constants.EXTRA_BEES_MOD_ID,
    name = "Frames",
    unlocalizedDescription = "extrabees.module.frames"
)
public class ModuleFrames implements IForestryModule {

    @Override
    public void preInit() {
        for (EnumHiveFrame frame : EnumHiveFrame.values()) {
            ExtraBees.proxy.registerItem(frame.getItem());
        }
    }

    @Override
    public void registerRecipes() {
        EnumHiveFrame.init();
    }
}
