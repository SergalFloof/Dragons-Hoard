package dragonshoard.forestry.genetics.machine;

import dragonshoard.forestry.core.machines.IMachineType;
import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.core.machines.ItemMachine;
import dragonshoard.forestry.genetics.machine.acclimatiser.PackageAcclimatiser;
import dragonshoard.forestry.genetics.machine.analyser.PackageAnalyser;
import dragonshoard.forestry.genetics.machine.genepool.PackageGenepool;
import dragonshoard.forestry.genetics.machine.incubator.PackageIncubator;
import dragonshoard.forestry.genetics.machine.lab.PackageLabMachine;
import dragonshoard.forestry.genetics.modules.ModuleMachine;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public enum LaboratoryMachine implements IMachineType {
	LabMachine(PackageLabMachine::new),
	Analyser(PackageAnalyser::new),
	Incubator(PackageIncubator::new),
	Genepool(PackageGenepool::new),
	Acclimatiser(PackageAcclimatiser::new);

	private final Supplier<MachinePackage> supplier;

	LaboratoryMachine(final Supplier<MachinePackage> supplier) {
		this.supplier = supplier;
	}

	@Override
	public Supplier<MachinePackage> getSupplier() {
		return supplier;
	}

	public ItemStack get(final int amount) {
	    ItemStack stack = new ItemStack(
	            ModuleMachine.getPackageLabMachine().getBlock(),
	            amount
	    );

	    ItemMachine.setMachineType(stack, this.ordinal());

	    return stack;
	}
}
