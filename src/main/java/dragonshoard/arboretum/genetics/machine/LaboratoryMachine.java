package dragonshoard.arboretum.genetics.machine;

import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

import dragonshoard.arboretum.core.machines.IMachineType;
import dragonshoard.arboretum.core.machines.ItemMachine;
import dragonshoard.arboretum.core.machines.MachinePackage;
import dragonshoard.arboretum.genetics.machine.acclimatiser.PackageAcclimatiser;
import dragonshoard.arboretum.genetics.machine.analyser.PackageAnalyser;
import dragonshoard.arboretum.genetics.machine.genepool.PackageGenepool;
import dragonshoard.arboretum.genetics.machine.incubator.PackageIncubator;
import dragonshoard.arboretum.genetics.machine.lab.PackageLabMachine;
import dragonshoard.arboretum.genetics.modules.ModuleMachine;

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
