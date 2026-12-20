package dragonshoard.arboretum.genetics.machine.acclimatiser;

import dragonshoard.arboretum.core.gui.minecraft.IMachineInformation;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventoryTransfer;
import dragonshoard.arboretum.core.machines.inventory.InventorySlot;
import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.arboretum.core.machines.power.ComponentPowerReceptor;
import dragonshoard.arboretum.genetics.core.GeneticsGUI;
import dragonshoard.arboretum.genetics.machine.ComponentGeneticGUI;
import dragonshoard.arboretum.genetics.machine.GeneticMachine;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

public class PackageAcclimatiser
        extends GeneticMachine.PackageGeneticBase
        implements IMachineInformation {

    public PackageAcclimatiser() {
        super("acclimatiser", 9857609);
    }

    @Override
    public void createMachine(final Machine machine) {
        new ComponentGeneticGUI(machine, GeneticsGUI.ACCLIMATISER);

        final ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        InventorySlot slotTarget = inventory.addSlot(
                Acclimatiser.SLOT_TARGET,
                getSlotRL("process")
        );

        slotTarget.setValidator(new SlotValidator.Individual());
        slotTarget.forbidInteraction();

        for (final InventorySlot slot : inventory.addSlotArray(
                Acclimatiser.SLOT_RESERVE,
                getSlotRL("input")
        )) {
            slot.forbidExtraction();
            slot.setValidator(new SlotValidator.Individual());
        }

        for (final InventorySlot slot : inventory.addSlotArray(
                Acclimatiser.SLOT_DRONE,
                getSlotRL("output")
        )) {
            slot.setReadOnly();
            slot.setValidator(new SlotValidator.Individual());
        }

        for (final InventorySlot slot : inventory.addSlotArray(
                Acclimatiser.SLOT_ACCLIMATISER,
                getSlotRL("acclimatiser")
        )) {
            slot.setValidator(new ValidatorAcclimatiserItem());
        }

        final ComponentInventoryTransfer transfer =
                new ComponentInventoryTransfer(machine);

        transfer.addRestock(
                Acclimatiser.SLOT_RESERVE,
                Acclimatiser.SLOT_TARGET,
                1
        );

        transfer.addStorage(
                Acclimatiser.SLOT_TARGET,
                Acclimatiser.SLOT_DRONE,
                stack -> {
                    NonNullList<ItemStack> stacks =
                            machine.getMachineUtil().getNonEmptyStacks(
                                    Acclimatiser.SLOT_ACCLIMATISER
                            );

                    return !Acclimatiser.canAcclimatise(stack, stacks);
                }
        );

        new ComponentPowerReceptor(machine, 5000);
        new AcclimatiserLogic(machine);
    }
}