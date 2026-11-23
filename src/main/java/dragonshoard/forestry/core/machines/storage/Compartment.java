package dragonshoard.forestry.core.machines.storage;

import dragonshoard.forestry.core.machines.IMachineType;
import dragonshoard.forestry.core.machines.MachinePackage;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.Supplier;

enum Compartment implements IMachineType {

    Compartment(StandardCompartment.PackageCompartment::new),
    CompartmentCopper(StandardCompartment.PackageCompartmentCopper::new),
    CompartmentBronze(StandardCompartment.PackageCompartmentBronze::new),
    CompartmentIron(StandardCompartment.PackageCompartmentIron::new),
    CompartmentGold(StandardCompartment.PackageCompartmentGold::new),
    CompartmentDiamond(StandardCompartment.PackageCompartmentDiamond::new);

    private final Supplier<MachinePackage> supplier;

    Compartment(Supplier<MachinePackage> supplier) {
        this.supplier = supplier;
    }

    @Override
    public Supplier<MachinePackage> getSupplier() {
        return supplier;
    }

    public ItemStack get(int amount) {
        return new ItemStack(
                ModuleStorage.getPackageCompartment().getBlock(),
                amount
        );
    }

    public abstract static class PackageCompartment extends MachinePackage {

        protected PackageCompartment(String uid) {
            super(uid);
        }

        @Override
        public BlockEntity createTileEntity() {
            return null;
        }
    }
}