package dragonshoard.binnie.core.machines.inventory;

import dragonshoard.binnie.core.machines.IMachine;
import dragonshoard.binnie.core.machines.MachineComponent;
import net.minecraft.inventory.IInventory;

public abstract class ComponentInventory extends MachineComponent implements IInventory {
	public ComponentInventory(final IMachine machine) {
		super(machine);
	}

	@Override
	public void markDirty() {
		IMachine machine = this.getMachine();
		machine.markDirty();
	}
}
