package dragonshoard.arboretum.botany.machines;

import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.botany.machines.designer.PackageDesigner;
import dragonshoard.arboretum.botany.machines.designer.Tileworker;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.machines.IMachineType;
import dragonshoard.arboretum.core.machines.MachinePackage;
import dragonshoard.arboretum.core.modules.BotanyModuleUIDs;
import dragonshoard.arboretum.factory.FactoryMachine;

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
        return FactoryMachine.TILEWORKER.get(i);
    }

}
