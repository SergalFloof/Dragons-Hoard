package dragonshoard.forestry.core.machines;


import java.util.function.Supplier;

public interface IMachineType {
	Supplier<MachinePackage> getSupplier();
}
