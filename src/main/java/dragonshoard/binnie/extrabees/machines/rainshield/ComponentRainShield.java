package dragonshoard.binnie.extrabees.machines.rainshield;

import dragonshoard.binnie.extrabees.utils.ComponentBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.core.machines.Machine;

public class ComponentRainShield extends ComponentBeeModifier implements IBeeModifier, IBeeListener {
	public ComponentRainShield(final Machine machine) {
		super(machine);
	}

	@Override
	public boolean isSealed() {
		return true;
	}
}
