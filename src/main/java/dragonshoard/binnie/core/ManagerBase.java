package dragonshoard.binnie.core;

public abstract class ManagerBase implements IInitializable {
	public ManagerBase() {
		dragonshoard.binnie.MANAGERS.add(this);
	}
}
