package dragonshoard.forestry.genetics.machine.lab;

import static dragonshoard.forestry.core.Constants.GENETICS_MOD_ID;

import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.TileEntityTESRMachine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.genetics.machine.GeneticMachine;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

public class PackageLabMachine extends GeneticMachine.PackageGeneticBase {
	public PackageLabMachine() {
		super("lab_machine", 16777215);
	}

	@Override
	public void createMachine(final Machine machine) {
		new ComponentGUIHolder(machine);
		new LabFX(machine);
		ComponentInventorySlots inventory = new ComponentInventorySlots(machine);
		inventory.addSlot(0, new ResourceLocation(GENETICS_MOD_ID, "lab_display"));
	}

	@Override
	public TileEntity createTileEntity() {
		return new TileEntityTESRMachine(this);
	}
}
