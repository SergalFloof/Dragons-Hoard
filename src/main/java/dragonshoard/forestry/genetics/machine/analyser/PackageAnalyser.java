package dragonshoard.forestry.genetics.machine.analyser;

import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.ComponentChargedSlots;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.inventory.ComponentInventoryTransfer;
import dragonshoard.forestry.core.machines.inventory.InventorySlot;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.machines.power.ComponentPowerReceptor;
import dragonshoard.forestry.genetics.core.GeneticsGUI;
import dragonshoard.forestry.genetics.item.GeneticsItems;
import dragonshoard.forestry.genetics.machine.ComponentGeneticGUI;
import dragonshoard.forestry.genetics.machine.GeneticMachine;
import dragonshoard.forestry.genetics.modules.ModuleMachine;
import net.minecraft.world.item.ItemStack;

public class PackageAnalyser
        extends GeneticMachine.PackageGeneticBase
        implements IMachineInformation {

    public PackageAnalyser() {
        super("analyser", 9961727);
    }

    @Override
    public void createMachine(final Machine machine) {
        new ComponentGeneticGUI(machine, GeneticsGUI.ANALYSER);

        ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        for (InventorySlot slot : inventory.addSlotArray(
                Analyser.SLOT_RESERVE,
                getSlotRL("input")
        )) {
            slot.setValidator(new SlotValidatorUnanalysed());
            slot.forbidExtraction();
        }

        InventorySlot slotTarget = inventory.addSlot(
                Analyser.SLOT_TARGET,
                getSlotRL("analyse")
        );
        slotTarget.setReadOnly();
        slotTarget.forbidInteraction();

        InventorySlot slotDye = inventory.addSlot(
                Analyser.SLOT_DYE,
                getSlotRL("dye")
        );
        slotDye.forbidExtraction();
        slotDye.setValidator(new DyeSlotValidator());

        for (InventorySlot slot : inventory.addSlotArray(
                Analyser.SLOT_FINISHED,
                getSlotRL("output")
        )) {
            slot.forbidInsertion();
            slot.setReadOnly();
        }

        ComponentInventoryTransfer transfer =
                new ComponentInventoryTransfer(machine);

        transfer.addRestock(
                Analyser.SLOT_RESERVE,
                Analyser.SLOT_TARGET,
                1
        );

        transfer.addStorage(
                Analyser.SLOT_TARGET,
                Analyser.SLOT_FINISHED,
                ManagerGenetics::isAnalysed
        );

        new ComponentChargedSlots(machine).addCharge(Analyser.SLOT_DYE);
        new ComponentPowerReceptor(machine, 500);
        new AnalyserLogic(machine);
        new AnalyserFX(machine);
    }

    private static class DyeSlotValidator extends SlotValidator {

        public DyeSlotValidator() {
            super(ModuleMachine.getSpriteDye());
        }

        @Override
        public boolean isValid(final ItemStack itemStack) {
            return ItemStack.isSameItem(
                    itemStack,
                    GeneticsItems.DNADye.get(1)
            );
        }

        @Override
        public String getTooltip() {
            return GeneticsItems.DNADye.get(1)
                    .getHoverName()
                    .getString();
        }
    }
}