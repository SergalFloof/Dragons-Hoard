package dragonshoard.binnie.genetics.machine;

import dragonshoard.binnie.genetics.machine.acclimatiser.PackageAcclimatiser;
import dragonshoard.binnie.genetics.machine.analyser.PackageAnalyser;
import dragonshoard.binnie.genetics.machine.genepool.PackageGenepool;
import dragonshoard.binnie.genetics.machine.incubator.PackageIncubator;
import dragonshoard.binnie.genetics.machine.lab.PackageLabMachine;
import dragonshoard.binnie.genetics.modules.ModuleMachine;
import dragonshoard.forestry.core.machines.IMachineType;
import dragonshoard.forestry.core.machines.MachinePackage;
import net.minecraft.item.ItemStack;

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
		return new ItemStack(ModuleMachine.getPackageLabMachine().getBlock(), amount, this.ordinal());
	}
}
