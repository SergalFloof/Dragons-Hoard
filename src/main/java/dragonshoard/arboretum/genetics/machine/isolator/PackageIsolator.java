
package dragonshoard.arboretum.genetics.machine.isolator;

import dragonshoard.arboretum.core.gui.minecraft.IMachineInformation;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.inventory.ComponentChargedSlots;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventoryTransfer;
import dragonshoard.arboretum.core.machines.inventory.ComponentTankContainer;
import dragonshoard.arboretum.core.machines.inventory.InventorySlot;
import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.arboretum.core.machines.power.ComponentPowerReceptor;
import dragonshoard.arboretum.genetics.core.GeneticsGUI;
import dragonshoard.arboretum.genetics.item.GeneticsItems;
import dragonshoard.arboretum.genetics.machine.ComponentGeneticGUI;
import dragonshoard.arboretum.genetics.machine.EthanolTankValidator;
import dragonshoard.arboretum.genetics.machine.GeneticMachine;
import dragonshoard.arboretum.genetics.modules.ModuleMachine;

public class PackageIsolator extends GeneticMachine.PackageGeneticBase
        implements IMachineInformation {

    public PackageIsolator() {
        super("isolator", 16740111);
    }

    @Override
    public void createMachine(final Machine machine) {
        new ComponentGeneticGUI(machine, GeneticsGUI.ISOLATOR);

        // Inventory
        final ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        InventorySlot slotEnzyme = inventory.addSlot(
                Isolator.SLOT_ENZYME,
                getSlotRL("enzyme")
        );

        slotEnzyme.setValidator(
                new SlotValidator.Item(
                        GeneticsItems.Enzyme.get(1),
                        ModuleMachine.getSpriteEnzyme()
                )
        );
        slotEnzyme.forbidExtraction();

        InventorySlot slotSequencer = inventory.addSlot(
                Isolator.SLOT_SEQUENCER_VIAL,
                getSlotRL("sequencervial")
        );

        slotSequencer.setValidator(
                new SlotValidator.Item(
                        GeneticsItems.EmptySequencer.get(1),
                        ModuleMachine.getSpriteSequencer()
                )
        );
        slotSequencer.forbidExtraction();

        for (InventorySlot slot : inventory.addSlotArray(
                Isolator.SLOT_RESERVE,
                getSlotRL("input")
        )) {
            slot.setValidator(new SlotValidator.Individual());
            slot.forbidExtraction();
        }

        InventorySlot slotTarget = inventory.addSlot(
                Isolator.SLOT_TARGET,
                getSlotRL("process")
        );

        slotTarget.setValidator(new SlotValidator.Individual());
        slotTarget.setReadOnly();
        slotTarget.forbidInteraction();

        InventorySlot slotResult = inventory.addSlot(
                Isolator.SLOT_RESULUT,
                getSlotRL("output")
        );

        slotResult.setReadOnly();
        slotResult.forbidInteraction();

        for (InventorySlot slot : inventory.addSlotArray(
                Isolator.SLOT_FINISHED,
                getSlotRL("output")
        )) {
            slot.setReadOnly();
            slot.forbidInsertion();
        }

        // Tanks
        new ComponentTankContainer(machine)
                .addTank(Isolator.TANK_ETHANOL, "input", 1000)
                .setValidator(new EthanolTankValidator());

        // Charged slots
        final ComponentChargedSlots chargedSlots =
                new ComponentChargedSlots(machine);

        chargedSlots.addCharge(Isolator.SLOT_ENZYME);

        // Inventory transfer
        final ComponentInventoryTransfer transfer =
                new ComponentInventoryTransfer(machine);

        transfer.addRestock(
                Isolator.SLOT_RESERVE,
                Isolator.SLOT_TARGET,
                1
        );

        transfer.addStorage(
                Isolator.SLOT_RESULUT,
                Isolator.SLOT_FINISHED
        );

        // Logic and power
        new ComponentPowerReceptor(machine, 20000);
        new IsolatorLogic(machine);
        new IsolatorFX(machine);
    }
}
