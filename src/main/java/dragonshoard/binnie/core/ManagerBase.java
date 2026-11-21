package dragonshoard.binnie.core;

import dragonshoard.forestry.core.modules.IModuleLifecycle;

public abstract class ManagerBase implements IModuleLifecycle {

    protected ManagerBase() {
        Binnie.MANAGERS.add(this);
    }
}