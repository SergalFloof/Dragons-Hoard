
package dragonshoard.forestry.genetics.machine;

import dragonshoard.forestry.core.machines.IMachineType;
import dragonshoard.forestry.core.machines.ItemMachine;
import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.genetics.machine.inoculator.PackageInoculator;
import dragonshoard.forestry.genetics.machine.isolator.PackageIsolator;
import dragonshoard.forestry.genetics.machine.polymeriser.PackagePolymeriser;
import dragonshoard.forestry.genetics.machine.sequencer.PackageSequencer;
import dragonshoard.forestry.genetics.modules.ModuleMachine;

import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public enum GeneticMachine implements IMachineType {
    Isolator(PackageIsolator::new),
    Sequencer(PackageSequencer::new),
    Polymeriser(PackagePolymeriser::new),
    Inoculator(PackageInoculator::new);

    private final Supplier<MachinePackage> supplier;

    GeneticMachine(final Supplier<MachinePackage> supplier) {
        this.supplier = supplier;
    }

    @Override
    public Supplier<MachinePackage> getSupplier() {
        return supplier;
    }

    public ItemStack get(final int count) {
        ItemStack stack = new ItemStack(
                ModuleMachine.getPackageGenetic().getBlock(),
                count
        );

        ItemMachine.setMachineType(stack, this.ordinal());
        return stack;
    }

    public abstract static class PackageGeneticBase extends MachinePackage {
        private final int colour;

        protected PackageGeneticBase(final String uid, final int flashColour) {
            super(uid);
            this.colour = flashColour;
        }
    }
}
