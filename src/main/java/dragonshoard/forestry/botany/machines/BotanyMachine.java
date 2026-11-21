package dragonshoard.forestry.botany.machines;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.IMachineType;
import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.botany.machines.designer.PackageDesigner;
import dragonshoard.forestry.botany.modules.ModuleMachine;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;
import dragonshoard.forestry.botany.machines.designer.Tileworker;

import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public enum BotanyMachine implements IMachineType {
	Tileworker(() -> {
		if (ForestryAPI.moduleManager.isModuleEnabled(Constants.BOTANY_MOD_ID, BotanyModuleUIDs.CERAMIC)) {
			return new PackageDesigner(new Tileworker());
		}
		return null;
	});

	private final Supplier<MachinePackage> supplier;

	BotanyMachine(final Supplier<MachinePackage> supplier) {
		this.supplier = supplier;
	}

	@Override
	public Supplier<MachinePackage> getSupplier() {
		return this.supplier;
	}

	public ItemStack get(final int i) {
	    ItemStack stack = new ItemStack(ModuleMachine.blockMachine, i);
	    stack.getOrCreateTag().putInt("MachineType", this.ordinal());
	    return stack;
	}

}
