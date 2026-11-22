package dragonshoard.forestry.core.gui.minecraft;

import dragonshoard.forestry.core.modules.IModuleLifecycle;

public class ModuleCraftGUI implements IModuleLifecycle {
	@Override
	public void preInit() {
		for (final GUIIcon icon : GUIIcon.values()) {
			icon.register();
		}
	}

	@Override
	public void init() {
	}

	@Override
	public void postInit() {

	}
}
