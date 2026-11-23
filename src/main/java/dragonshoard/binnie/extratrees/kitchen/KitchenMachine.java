
package dragonshoard.binnie.extratrees.kitchen;

import dragonshoard.binnie.extratrees.modules.ModuleKitchen;
import dragonshoard.forestry.core.machines.IMachineType;
import dragonshoard.forestry.core.machines.ItemMachine;
import dragonshoard.forestry.core.machines.MachinePackage;

import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public enum KitchenMachine implements IMachineType {

    // TODO implement
    Worktop(() -> null),
    Cupboard(() -> null),
    BottleRack(BottleRack.PackageBottleRack::new);

    private final Supplier<MachinePackage> supplier;

    KitchenMachine(final Supplier<MachinePackage> supplier) {
        this.supplier = supplier;
    }

    @Override
    public Supplier<MachinePackage> getSupplier() {
        return this.supplier;
    }

    public ItemStack get(final int count) {
        final ItemStack stack = new ItemStack(
                ModuleKitchen.blockKitchen,
                count
        );

        ItemMachine.setMachineType(stack, this.ordinal());

        return stack;
    }

    public abstract static class PackageKitchenMachine extends MachinePackage {

        protected PackageKitchenMachine(final String uid) {
            super(uid);
        }
    }
}
