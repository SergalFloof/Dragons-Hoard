
package dragonshoard.arboretum.genetics.machine;

import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

import dragonshoard.arboretum.core.machines.IMachineType;
import dragonshoard.arboretum.core.machines.ItemMachine;
import dragonshoard.arboretum.core.machines.MachinePackage;
import dragonshoard.arboretum.genetics.machine.inoculator.PackageInoculator;
import dragonshoard.arboretum.genetics.machine.isolator.PackageIsolator;
import dragonshoard.arboretum.genetics.machine.polymeriser.PackagePolymeriser;
import dragonshoard.arboretum.genetics.machine.sequencer.PackageSequencer;
import dragonshoard.arboretum.genetics.modules.ModuleMachine;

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
