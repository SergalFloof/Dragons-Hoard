package dragonshoard.arboretum.core.machines.storage;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.Supplier;

import dragonshoard.arboretum.core.machines.IMachineType;
import dragonshoard.arboretum.core.machines.MachinePackage;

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