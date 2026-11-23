
package dragonshoard.forestry.genetics.machine;

import dragonshoard.forestry.core.machines.IMachineType;
import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.core.machines.ItemMachine;
import dragonshoard.forestry.genetics.machine.splicer.PackageSplicer;
import dragonshoard.forestry.genetics.modules.ModuleMachine;

import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public enum AdvGeneticMachine implements IMachineType {

    Splicer(PackageSplicer::new);

    private final Supplier<MachinePackage> supplier;

    AdvGeneticMachine(final Supplier<MachinePackage> supplier) {
        this.supplier = supplier;
    }

    @Override
    public Supplier<MachinePackage> getSupplier() {
        return this.supplier;
    }

    public ItemStack get(final int count) {
        final ItemStack stack = new ItemStack(
                ModuleMachine.getPackageAdvGenetic().getBlock(),
                count
        );

        ItemMachine.setMachineType(stack, this.ordinal());

        return stack;
    }

    public abstract static class PackageAdvGeneticBase
            extends GeneticMachine.PackageGeneticBase {

        protected PackageAdvGeneticBase(
                final String uid,
                final int flashColour,
                final boolean powered
        ) {
            super(uid, flashColour);
        }
    }
}
