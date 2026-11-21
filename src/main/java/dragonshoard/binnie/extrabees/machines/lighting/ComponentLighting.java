package dragonshoard.binnie.extrabees.machines.lighting;

import dragonshoard.binnie.extrabees.utils.ComponentBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.core.machines.Machine;

public class ComponentLighting extends ComponentBeeModifier implements IBeeModifier, IBeeListener {
	public ComponentLighting(final Machine machine) {
		super(machine);
	}

	@Override
	public boolean isSelfLighted() {
		return true;
	}
}
