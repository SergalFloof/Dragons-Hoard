package dragonshoard.binnie.core.modules;

import dragonshoard.binnie.core.AbstractMod;
import dragonshoard.forestry.api.core.ForestryAPI;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public abstract class BlankModuleContainer extends AbstractMod {
	protected final ModuleContainer container;

	public BlankModuleContainer() {
		super();
		this.container = new ModuleContainer(getModId(), this::isAvailable);
		ForestryAPI.moduleManager.registerContainers(container);
	}

	@Override
	protected void preInitModules(FMLPreInitializationEvent event) {
		container.runPreInit(event);
	}

	@Override
	public void init(FMLInitializationEvent event) {
		super.init(event);
		container.runInit(event);
	}

	@Override
	public void postInit(FMLPostInitializationEvent event) {
		super.postInit(event);
		container.runPostInit(event);
	}
}
