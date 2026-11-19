package dragonshoard.binnie.core.machines.inventory;

import dragonshoard.binnie.core.machines.IMachine;
import dragonshoard.binnie.core.machines.MachineComponent;

import net.minecraft.world.Container;

public abstract class ComponentInventory extends MachineComponent implements Container {

    public ComponentInventory(IMachine machine) {
        super(machine);
    }

    @Override
    public void setChanged() {
        this.getMachine().markDirty();
    }
}