package dragonshoard.binnie.extratrees.kitchen;

import dragonshoard.binnie.extratrees.modules.ModuleKitchen;
import dragonshoard.forestry.core.machines.IMachineType;
import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.core.machines.TileEntityMachine;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import java.util.function.Supplier;

public enum KitchenMachine implements IMachineType {
	// TODO implement
	Worktop(() -> null),
	Cupboard(() -> null),
	BottleRack(dragonshoard.binnie.extratrees.kitchen.BottleRack.PackageBottleRack::new);

	private final Supplier<MachinePackage> supplier;

	KitchenMachine(final Supplier<MachinePackage> supplier) {
		this.supplier = supplier;
	}

	@Override
	public Supplier<MachinePackage> getSupplier() {
		return supplier;
	}

	public ItemStack get(final int i) {
		return new ItemStack(ModuleKitchen.blockKitchen, i, this.ordinal());
	}

	public abstract static class PackageKitchenMachine extends MachinePackage {

		protected PackageKitchenMachine(final String uid) {
			super(uid);
		}

		@Override
		public TileEntity createTileEntity() {
			return new TileEntityMachine(this);
		}

	}
}
