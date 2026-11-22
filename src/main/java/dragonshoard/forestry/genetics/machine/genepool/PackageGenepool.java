package dragonshoard.forestry.genetics.machine.genepool;

import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.TileEntityMachine;
import dragonshoard.forestry.core.machines.inventory.ComponentChargedSlots;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.inventory.ComponentInventoryTransfer;
import dragonshoard.forestry.core.machines.inventory.ComponentTankContainer;
import dragonshoard.forestry.core.machines.inventory.InventorySlot;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.machines.inventory.TankSlot;
import dragonshoard.forestry.core.machines.power.ComponentPowerReceptor;
import dragonshoard.forestry.genetics.core.GeneticsGUI;
import dragonshoard.forestry.genetics.item.GeneticsItems;
import dragonshoard.forestry.genetics.machine.ComponentGeneticGUI;
import dragonshoard.forestry.genetics.machine.EthanolTankValidator;
import dragonshoard.forestry.genetics.machine.GeneticMachine;
import dragonshoard.forestry.genetics.modules.ModuleMachine;
import net.minecraft.tileentity.TileEntity;

public class PackageGenepool extends GeneticMachine.PackageGeneticBase implements IMachineInformation {
	public PackageGenepool() {
		super("genepool", 12661942);
	}

	@Override
	public void createMachine(final Machine machine) {
		new ComponentGeneticGUI(machine, GeneticsGUI.GENEPOOL);
		ComponentInventorySlots inventory = new ComponentInventorySlots(machine);
		InventorySlot slotEnzyme = inventory.addSlot(Genepool.SLOT_ENZYME, getSlotRL("enzyme"));
		slotEnzyme.setValidator(new SlotValidator.Item(GeneticsItems.Enzyme.get(1), ModuleMachine.getSpriteEnzyme()));
		slotEnzyme.forbidExtraction();
		InventorySlot slotProcess = inventory.addSlot(Genepool.SLOT_BEE, getSlotRL("process"));
		slotProcess.setValidator(new SlotValidator.Individual());
		slotProcess.setReadOnly();
		slotProcess.forbidExtraction();
		for (InventorySlot slot : inventory.addSlotArray(Genepool.SLOT_RESERVE, getSlotRL("input"))) {
			slot.setValidator(new SlotValidator.Individual());
			slot.forbidExtraction();
		}
		ComponentTankContainer tanks = new ComponentTankContainer(machine);
		TankSlot tankDNA = tanks.addTank(Genepool.TANK_DNA, "output", 2000);
		tankDNA.setReadOnly();
		TankSlot tankEthanol = tanks.addTank(Genepool.TANK_ETHANOL, "input", 1000);
		tankEthanol.forbidExtraction();
		tankEthanol.setValidator(new EthanolTankValidator());
		ComponentInventoryTransfer transfer = new ComponentInventoryTransfer(machine);
		transfer.addRestock(Genepool.SLOT_RESERVE, Genepool.SLOT_BEE, 1);
		new ComponentPowerReceptor(machine, 1600);
		new GenepoolLogic(machine);
		ComponentChargedSlots chargedSlots = new ComponentChargedSlots(machine);
		chargedSlots.addCharge(Genepool.SLOT_ENZYME);
		new GenepoolFX(machine);
	}

	@Override
	public TileEntity createTileEntity() {
		return new TileEntityMachine(this);
	}

}
