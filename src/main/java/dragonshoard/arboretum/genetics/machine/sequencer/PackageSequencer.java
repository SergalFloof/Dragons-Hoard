
package dragonshoard.arboretum.genetics.machine.sequencer;

import dragonshoard.arboretum.core.gui.minecraft.IMachineInformation;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.inventory.ComponentChargedSlots;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventoryTransfer;
import dragonshoard.arboretum.core.machines.inventory.InventorySlot;
import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.arboretum.core.machines.power.ComponentPowerReceptor;
import dragonshoard.arboretum.genetics.core.GeneticsGUI;
import dragonshoard.arboretum.genetics.item.GeneticsItems;
import dragonshoard.arboretum.genetics.machine.ComponentGeneticGUI;
import dragonshoard.arboretum.genetics.machine.GeneticMachine;
import dragonshoard.arboretum.genetics.modules.ModuleMachine;

public class PackageSequencer
        extends GeneticMachine.PackageGeneticBase
        implements IMachineInformation {

    public PackageSequencer() {
        super("sequencer", 12058418);
    }

    @Override
    public void createMachine(final Machine machine) {
        new ComponentGeneticGUI(machine, GeneticsGUI.SEQUENCER);

        ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        // Fluorescent dye slot
        InventorySlot slotDye = inventory.addSlot(
                Sequencer.SLOT_DYE,
                getSlotRL("dye")
        );

        slotDye.setValidator(
                new SlotValidator.Item(
                        GeneticsItems.FluorescentDye.get(1),
                        ModuleMachine.getSpriteDye()
                )
        );
        slotDye.forbidExtraction();

        // Unsequenced reserve slots
        for (InventorySlot slot : inventory.addSlotArray(
                Sequencer.SLOT_RESERVE,
                getSlotRL("input")
        )) {
            slot.setValidator(new SlotValidatorUnsequenced());
            slot.forbidExtraction();
        }

        // Sequencing target slot
        InventorySlot slotTarget = inventory.addSlot(
                Sequencer.SLOT_TARGET,
                getSlotRL("process")
        );

        slotTarget.setValidator(new SlotValidatorUnsequenced());
        slotTarget.setReadOnly();
        slotTarget.forbidInteraction();

        // Completed sequence slot
        InventorySlot slotDone = inventory.addSlot(
                Sequencer.SLOT_DONE,
                getSlotRL("output")
        );

        slotDone.setReadOnly();

        // Automatically move items from reserve to target
        ComponentInventoryTransfer transfer =
                new ComponentInventoryTransfer(machine);

        transfer.addRestock(
                Sequencer.SLOT_RESERVE,
                Sequencer.SLOT_TARGET,
                1
        );

        new ComponentChargedSlots(machine).addCharge(0);
        new ComponentPowerReceptor(machine, 10000);

        new SequencerLogic(machine);
        new SequencerFX(machine);
    }
}
