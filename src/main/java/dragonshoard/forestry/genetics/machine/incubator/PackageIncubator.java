package dragonshoard.forestry.genetics.machine.incubator;

import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.TileEntityMachine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.inventory.ComponentTankContainer;
import dragonshoard.forestry.core.machines.inventory.InventorySlot;
import dragonshoard.forestry.core.machines.power.ComponentPowerReceptor;
import dragonshoard.forestry.genetics.core.GeneticsGUI;
import dragonshoard.forestry.genetics.machine.ComponentGeneticGUI;
import dragonshoard.forestry.genetics.machine.GeneticMachine;
import net.minecraft.tileentity.TileEntity;

public class PackageIncubator extends GeneticMachine.PackageGeneticBase implements IMachineInformation {
	public PackageIncubator() {
		super("incubator", 16767313);
	}

	@Override
	public void createMachine(final Machine machine) {
		new ComponentGeneticGUI(machine, GeneticsGUI.INCUBATOR);
		ComponentInventorySlots inventory = new ComponentInventorySlots(machine);
		for (InventorySlot slot : inventory.addSlotArray(Incubator.SLOT_QUEUE, getSlotRL("input"))) {
			slot.forbidExtraction();
		}
		InventorySlot slotIncubator = inventory.addSlot(Incubator.SLOT_INCUBATOR, getSlotRL("incubator"));
		slotIncubator.forbidInteraction();
		for (InventorySlot slot : inventory.addSlotArray(Incubator.SLOT_OUTPUT, getSlotRL("output"))) {
			slot.setReadOnly();
		}
		new ComponentPowerReceptor(machine, 2000);
		ComponentTankContainer tanks = new ComponentTankContainer(machine);
		tanks.addTank(Incubator.TANK_INPUT, "input", 2000).forbidExtraction();
		tanks.addTank(Incubator.TANK_OUTPUT, "output", 2000).setReadOnly();
		new IncubatorLogic(machine);
	}

	@Override
	public TileEntity createTileEntity() {
		return new TileEntityMachine(this);
	}

}
