
package dragonshoard.arboretum.genetics.machine.splicer;

import dragonshoard.arboretum.api.genetics.IItemSerum;
import dragonshoard.arboretum.core.gui.minecraft.IMachineInformation;
import dragonshoard.arboretum.core.machines.IMachine;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.MachineUtil;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventoryTransfer;
import dragonshoard.arboretum.core.machines.inventory.InventorySlot;
import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.arboretum.core.machines.power.ComponentPowerReceptor;
import dragonshoard.arboretum.genetics.core.GeneticsGUI;
import dragonshoard.arboretum.genetics.genetics.Engineering;
import dragonshoard.arboretum.genetics.machine.AdvGeneticMachine;
import dragonshoard.arboretum.genetics.machine.ComponentGeneticGUI;
import dragonshoard.arboretum.genetics.modules.ModuleMachine;
import dragonshoard.core.util.Translator;
import net.minecraft.world.item.ItemStack;

public class PackageSplicer
        extends AdvGeneticMachine.PackageAdvGeneticBase
        implements IMachineInformation {

    public PackageSplicer() {
        super("splicer", 14819893, true);
    }

    @Override
    public void createMachine(final Machine machine) {
        new ComponentGeneticGUI(machine, GeneticsGUI.SPLICER);

        final ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        final InventorySlot slotSerumVial = inventory.addSlot(
                Splicer.SLOT_SERUM_VIAL,
                getSlotRL("serum.active")
        );

        slotSerumVial.forbidInteraction();
        slotSerumVial.setReadOnly();

        final SlotValidator serumValid = new SerumSlotValidator();
        slotSerumVial.setValidator(serumValid);

        for (final InventorySlot slot : inventory.addSlotArray(
                Splicer.SLOT_SERUM_RESERVE,
                getSlotRL("serum.input")
        )) {
            slot.setValidator(serumValid);
            slot.forbidExtraction();
        }

        for (final InventorySlot slot : inventory.addSlotArray(
                Splicer.SLOT_SERUM_EXPENDED,
                getSlotRL("serum.output")
        )) {
            slot.setValidator(serumValid);
            slot.setReadOnly();
        }

        for (final InventorySlot slot : inventory.addSlotArray(
                Splicer.SLOT_RESERVE,
                getSlotRL("input")
        )) {
            slot.forbidExtraction();
            slot.setValidator(new ValidatorIndividualInoculate());
        }

        final InventorySlot slotTarget = inventory.addSlot(
                Splicer.SLOT_TARGET,
                getSlotRL("process")
        );

        slotTarget.setValidator(new ValidatorIndividualInoculate());
        slotTarget.setReadOnly();
        slotTarget.forbidInteraction();

        for (final InventorySlot slot : inventory.addSlotArray(
                Splicer.SLOT_FINISHED,
                getSlotRL("output")
        )) {
            slot.setReadOnly();
            slot.forbidInsertion();
            slot.setValidator(new ValidatorIndividualInoculate());
        }

        final ComponentInventoryTransfer transfer =
                new ComponentInventoryTransfer(machine);

        transfer.addRestock(
                Splicer.SLOT_RESERVE,
                Splicer.SLOT_TARGET,
                1
        );

        transfer.addRestock(
                Splicer.SLOT_SERUM_RESERVE,
                Splicer.SLOT_SERUM_VIAL
        );

        transfer.addStorage(
                Splicer.SLOT_SERUM_VIAL,
                Splicer.SLOT_SERUM_EXPENDED,
                stack -> Engineering.getCharges(stack) == 0
        );

        transfer.addStorage(
                Splicer.SLOT_TARGET,
                Splicer.SLOT_FINISHED,
                stack -> {
                    if (stack.isEmpty()) {
                        return false;
                    }

                    final IMachine machine1 = transfer.getMachine();
                    final MachineUtil machineUtil =
                            machine1.getMachineUtil();

                    final SplicerLogic logic =
                            machine1.getInterface(SplicerLogic.class);

                    return !machineUtil
                            .getStack(Splicer.SLOT_SERUM_VIAL)
                            .isEmpty()
                            && logic != null
                            && logic.isValidSerum() != null;
                }
        );

        new ComponentPowerReceptor(machine, 20000);
        new SplicerLogic(machine);
        new SplicerFX(machine);
    }

    private static class SerumSlotValidator extends SlotValidator {

        public SerumSlotValidator() {
            super(ModuleMachine.getSpriteSerum());
        }

        @Override
        public boolean isValid(final ItemStack itemStack) {
            return !itemStack.isEmpty()
                    && itemStack.getItem() instanceof IItemSerum;
        }

        @Override
        public String getTooltip() {
            return Translator.translateToLocal(
                    "genetics.machine.adv_machine.splicer.tooltips.slots.serum"
            );
        }
    }
}
