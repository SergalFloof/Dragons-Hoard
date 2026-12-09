
package dragonshoard.forestry.factory;

import java.util.function.Supplier;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.IMachineType;
import dragonshoard.forestry.core.machines.ItemMachine;
import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.factory.machines.brewery.BreweryMachine;
import dragonshoard.forestry.factory.machines.designer.DesignerType;
import dragonshoard.forestry.factory.machines.designer.PackageDesigner;
import dragonshoard.forestry.factory.machines.distillery.DistilleryMachine;
import dragonshoard.forestry.factory.machines.fruitpress.FruitPressMachine;
import dragonshoard.forestry.factory.machines.lumbermill.LumbermillMachine;
import dragonshoard.forestry.factory.machines.nursery.Nursery;
import dragonshoard.forestry.botany.machines.designer.Tileworker;
import dragonshoard.forestry.botany.machines.designer.PackageDesigner;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;
import net.minecraft.world.item.ItemStack;

public enum FactoryMachine implements IMachineType {

	LUMBERMILL(LumbermillMachine::new),

	FRUIT_PRESS(FruitPressMachine::new),

	BREWERY(BreweryMachine::new),

	DISTILLERY(DistilleryMachine::new),

	WOODWORKER(() -> {
		if (ForestryAPI.moduleManager.isModuleEnabled(
				Constants.ASSETS,
				ForestryModuleUids.CARPENTRY
				)) {
			return new PackageDesigner(DesignerType.Woodworker);
		}
		return null;
	}),

	PANELWORKER(() -> {
		if (ForestryAPI.moduleManager.isModuleEnabled(
				Constants.ASSETS,
				ForestryModuleUids.CARPENTRY
				)) {
			return new PackageDesigner(DesignerType.Panelworker);
		}
		return null;
	}),

	NURSERY(Nursery.PackageNursery::new),

	GLASSWORKER(() -> {
		if (ForestryAPI.moduleManager.isModuleEnabled(
				Constants.ASSETS,
				ForestryModuleUids.CARPENTRY
				)) {
			return new PackageDesigner(DesignerType.GlassWorker);
		}
		return null;
	}),

	TILEWORKER(() -> {
		if (ForestryAPI.moduleManager.isModuleEnabled(
				Constants.BOTANY_MOD_ID,
				BotanyModuleUIDs.CERAMIC
				)) {
			return new PackageDesigner(new Tileworker());
		}
		return null;
	});

	private final Supplier<MachinePackage> supplier;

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
