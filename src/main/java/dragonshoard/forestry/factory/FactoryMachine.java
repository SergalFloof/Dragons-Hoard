
package dragonshoard.forestry.factory;

import java.util.function.Supplier;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.IMachineType;
import dragonshoard.forestry.core.machines.ItemMachine;
import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;
import dragonshoard.forestry.factory.machines.brewery.BreweryMachine;
import dragonshoard.forestry.factory.machines.designer.DesignerType;
import dragonshoard.forestry.factory.machines.designer.PackageDesigner;
import dragonshoard.forestry.factory.machines.distillery.DistilleryMachine;
import dragonshoard.forestry.factory.machines.fruitpress.FruitPressMachine;
import dragonshoard.forestry.factory.machines.lumbermill.LumbermillMachine;
import dragonshoard.forestry.factory.machines.nursery.Nursery;
import dragonshoard.forestry.core.machines.BlockMachine;
import dragonshoard.forestry.core.machines.ItemMachine;

import net.minecraft.world.item.ItemStack;

public enum FactoryMachine implements IMachineType {

	LUMBERMILL(LumbermillMachine::new),

	FRUIT_PRESS(FruitPressMachine::new),

	BREWERY(BreweryMachine::new),

	DISTILLERY(DistilleryMachine::new),

	WOODWORKER(() -> {
		if (ForestryAPI.moduleManager.isModuleEnabled(
				Constants.EXTRA_TREES_MOD_ID,
				ExtraTreesModuleUIDs.CARPENTRY
				)) {
			return new PackageDesigner(DesignerType.Woodworker);
		}
		return null;
	}),

	PANELWORKER(() -> {
		if (ForestryAPI.moduleManager.isModuleEnabled(
				Constants.EXTRA_TREES_MOD_ID,
				ExtraTreesModuleUIDs.CARPENTRY
				)) {
			return new PackageDesigner(DesignerType.Panelworker);
		}
		return null;
	}),

	NURSERY(Nursery.PackageNursery::new),

	GLASSWORKER(() -> {
		if (ForestryAPI.moduleManager.isModuleEnabled(
				Constants.EXTRA_TREES_MOD_ID,
				ExtraTreesModuleUIDs.CARPENTRY
				)) {
			return new PackageDesigner(DesignerType.GlassWorker);
		}
		return null;
	});

	private final Supplier<MachinePackage> supplier;

	public static BlockMachine blockMachine;

	FactoryMachine(Supplier<MachinePackage> supplier) {
		this.supplier = supplier;
	}

	@Override
	public Supplier<MachinePackage> getSupplier() {
		return this.supplier;
	}

	public ItemStack get(int count) {
		ItemStack stack = new ItemStack(
				ModuleFactory.blockMachine,
				count
				);

		ItemMachine.setMachineType(stack, this.ordinal());
		return stack;
	}

	public abstract static class PackageFactoryMachine
	extends MachinePackage {

		protected PackageFactoryMachine(String uid) {
			super(uid);
		}
	}
}
