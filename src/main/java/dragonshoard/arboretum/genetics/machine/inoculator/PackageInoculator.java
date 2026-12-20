
package dragonshoard.arboretum.genetics.machine.inoculator;

import dragonshoard.arboretum.api.genetics.IItemSerum;
import dragonshoard.arboretum.core.gui.minecraft.IMachineInformation;
import dragonshoard.arboretum.core.machines.IMachine;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventoryTransfer;
import dragonshoard.arboretum.core.machines.inventory.ComponentTankContainer;
import dragonshoard.arboretum.core.machines.inventory.InventorySlot;
import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.arboretum.core.machines.inventory.TankValidator;
import dragonshoard.arboretum.core.machines.power.ComponentPowerReceptor;
import dragonshoard.arboretum.genetics.core.GeneticsGUI;
import dragonshoard.arboretum.genetics.genetics.Engineering;
import dragonshoard.arboretum.genetics.item.GeneticLiquid;
import dragonshoard.arboretum.genetics.machine.ComponentGeneticGUI;
import dragonshoard.arboretum.genetics.machine.GeneticMachine;
import dragonshoard.arboretum.genetics.modules.ModuleMachine;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;

public class PackageInoculator extends GeneticMachine.PackageGeneticBase
        implements IMachineInformation {

    public PackageInoculator() {
        super("inoculator", 14819893);
    }

    @Override
    public void createMachine(final Machine machine) {
        new ComponentGeneticGUI(machine, GeneticsGUI.INOCULATOR);

        final ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        InventorySlot slotSerumVial = inventory.addSlot(
                Inoculator.SLOT_SERUM_VIAL,
                getSlotRL("serum.active")
        );

        slotSerumVial.forbidInteraction();
        slotSerumVial.setReadOnly();

        final SlotValidator serumValid = new SerumSlotValidator();
        slotSerumVial.setValidator(serumValid);

        for (InventorySlot slot : inventory.addSlotArray(
                Inoculator.SLOT_SERUM_RESERVE,
                getSlotRL("serum.input")
        )) {
            slot.setValidator(serumValid);
            slot.forbidExtraction();
        }

        for (InventorySlot slot : inventory.addSlotArray(
                Inoculator.SLOT_SERUM_EXPENDED,
                getSlotRL("serum.output")
        )) {
            slot.setValidator(serumValid);
            slot.setReadOnly();
        }

        for (InventorySlot slot : inventory.addSlotArray(
                Inoculator.SLOT_RESERVE,
                getSlotRL("input")
        )) {
            slot.forbidExtraction();
            slot.setValidator(new ValidatorIndividualInoculate());
        }

        InventorySlot slotTarget = inventory.addSlot(
                Inoculator.SLOT_TARGET,
                getSlotRL("process")
        );

        slotTarget.setValidator(new ValidatorIndividualInoculate());
        slotTarget.setReadOnly();
        slotTarget.forbidInteraction();

        for (InventorySlot slot : inventory.addSlotArray(
                Inoculator.SLOT_FINISHED,
                getSlotRL("output")
        )) {
            slot.setReadOnly();
            slot.forbidInsertion();
            slot.setValidator(new ValidatorIndividualInoculate());
        }

        final ComponentInventoryTransfer transfer =
                new ComponentInventoryTransfer(machine);

        transfer.addRestock(
                Inoculator.SLOT_RESERVE,
                Inoculator.SLOT_TARGET,
                1
        );

        transfer.addRestock(
                Inoculator.SLOT_SERUM_RESERVE,
                Inoculator.SLOT_SERUM_VIAL
        );

        transfer.addStorage(
                Inoculator.SLOT_SERUM_VIAL,
                Inoculator.SLOT_SERUM_EXPENDED,
                stack -> Engineering.getCharges(stack) == 0
        );

        transfer.addStorage(
                Inoculator.SLOT_TARGET,
                Inoculator.SLOT_FINISHED,
                stack -> {
                    if (!stack.isEmpty()) {
                        IMachine machine1 = transfer.getMachine();

                        return !machine1.getMachineUtil()
                                .getStack(Inoculator.SLOT_SERUM_VIAL)
                                .isEmpty()
                                && machine1.getInterface(InoculatorLogic.class)
                                .isValidSerum() != null;
                    }

                    return false;
                }
        );

        new ComponentPowerReceptor(machine, 15000);
        new InoculatorLogic(machine);
        new InoculatorFX(machine);

        new ComponentTankContainer(machine)
                .addTank(Inoculator.TANK_VEKTOR, "input", 1000)
                .setValidator(new BacteriaVectorTankValidator());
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
            return "Serum Vials & Arrays";
        }
    }

    private static class BacteriaVectorTankValidator extends TankValidator {

        @Override
        public boolean isValid(final FluidStack fluidStack) {
            return !fluidStack.isEmpty()
                    && GeneticLiquid.BacteriaVector.get(1)
                    .isFluidEqual(fluidStack);
        }

        @Override
        public String getTooltip() {
            return GeneticLiquid.BacteriaVector.toString();
        }
    }
}
