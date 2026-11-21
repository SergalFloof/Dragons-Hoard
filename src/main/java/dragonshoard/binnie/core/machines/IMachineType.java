package dragonshoard.binnie.core.machines;

import dragonshoard.binnie.core.network.IOrdinaled;
import dragonshoard.forestry.core.machines.MachinePackage;

import java.util.function.Supplier;

public interface IMachineType extends IOrdinaled {
	Supplier<MachinePackage> getSupplier();
}
