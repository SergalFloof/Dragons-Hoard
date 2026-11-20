package dragonshoard.binnie.botany.machines;

import dragonshoard.binnie.botany.machines.designer.PackageDesigner;
import dragonshoard.binnie.botany.machines.designer.Tileworker;
import dragonshoard.binnie.botany.modules.ModuleMachine;
import dragonshoard.binnie.core.Constants;
import dragonshoard.binnie.core.machines.IMachineType;
import dragonshoard.binnie.core.machines.MachinePackage;
import dragonshoard.binnie.core.modules.BotanyModuleUIDs;
import dragonshoard.forestry.api.core.ForestryAPI;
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
