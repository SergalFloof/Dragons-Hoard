package dragonshoard.forestry.core.machines;

import dragonshoard.binnie.core.network.IOrdinaled;

import java.util.function.Supplier;

public interface IMachineType extends IOrdinaled {
	Supplier<MachinePackage> getSupplier();
}
