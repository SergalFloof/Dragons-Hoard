package dragonshoard.binnie.core;

import dragonshoard.binnie.core.config.ManagerConfig;
import dragonshoard.binnie.core.machines.ManagerMachine;
import dragonshoard.binnie.core.resource.ManagerResource;
import dragonshoard.forestry.core.fluids.ManagerLiquid;
import dragonshoard.forestry.core.genetics.ManagerGenetics;

import java.util.ArrayList;
import java.util.List;

public final class Binnie {
	public static final List<ManagerBase> MANAGERS = new ArrayList<>();
	public static final ManagerGenetics GENETICS = new ManagerGenetics();
	public static final ManagerConfig CONFIGURATION = new ManagerConfig();
	public static final ManagerLiquid LIQUID = new ManagerLiquid();
	public static final ManagerMachine MACHINE = new ManagerMachine();
	public static final ManagerResource RESOURCE = new ManagerResource();
}
