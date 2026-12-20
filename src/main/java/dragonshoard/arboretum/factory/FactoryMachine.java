
package dragonshoard.arboretum.factory;

import java.util.function.Supplier;

import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.botany.machines.designer.Tileworker;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.machines.IMachineType;
import dragonshoard.arboretum.core.machines.ItemMachine;
import dragonshoard.arboretum.core.machines.MachinePackage;
import dragonshoard.arboretum.core.modules.BotanyModuleUIDs;
import dragonshoard.arboretum.factory.machines.brewery.BreweryMachine;
import dragonshoard.arboretum.factory.machines.designer.DesignerType;
import dragonshoard.arboretum.factory.machines.designer.PackageDesigner;
import dragonshoard.arboretum.factory.machines.distillery.DistilleryMachine;
import dragonshoard.arboretum.factory.machines.fruitpress.FruitPressMachine;
import dragonshoard.arboretum.factory.machines.lumbermill.LumbermillMachine;
import dragonshoard.arboretum.factory.machines.nursery.Nursery;
import dragonshoard.arboretum.modules.ForestryModuleUids;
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

	PANELWORKER(() -> null), // Retained to preserve machine metadata IDs.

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
			return new dragonshoard.arboretum.botany.machines.designer.PackageDesigner(new Tileworker());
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
