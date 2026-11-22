package dragonshoard.binnie.extratrees.kitchen;

import dragonshoard.binnie.extratrees.gui.ExtraTreesGUID;
import dragonshoard.binnie.extratrees.machines.ExtraTreeMachine;
import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.ComponentTankContainer;

public class BottleRack {
	public static class PackageBottleRack extends KitchenMachine.PackageKitchenMachine implements IMachineInformation {
		public PackageBottleRack() {
			super("bottleRack");
		}

		@Override
		public void createMachine(final Machine machine) {
			new ExtraTreeMachine.ComponentExtraTreeGUI(machine, ExtraTreesGUID.KITCHEN_BOTTLE_RACK);
			final ComponentTankContainer inventory = new ComponentTankContainer(machine);
			for (int x = 0; x < 36; ++x) {
				inventory.addTank(x, "input", 1000);
				inventory.getTankSlot(x);
			}
		}
	}
}
