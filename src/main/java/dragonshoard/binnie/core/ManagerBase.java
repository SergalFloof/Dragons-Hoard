package dragonshoard.binnie.core;

public abstract class ManagerBase implements IInitializable {

    protected ManagerBase() {
        Binnie.MANAGERS.add(this);
    }
}