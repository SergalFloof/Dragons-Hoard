
package dragonshoard.arboretum.genetics.machine.polymeriser;

import dragonshoard.arboretum.core.gui.minecraft.IMachineInformation;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.inventory.ComponentChargedSlots;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventoryTransfer;
import dragonshoard.arboretum.core.machines.inventory.ComponentTankContainer;
import dragonshoard.arboretum.core.machines.inventory.InventorySlot;
import dragonshoard.arboretum.core.machines.inventory.TankValidator;
import dragonshoard.arboretum.core.machines.power.ComponentPowerReceptor;
import dragonshoard.arboretum.genetics.core.GeneticsGUI;
import dragonshoard.arboretum.genetics.item.GeneticLiquid;
import dragonshoard.arboretum.genetics.machine.ComponentGeneticGUI;
import dragonshoard.arboretum.genetics.machine.GeneticMachine;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fluids.FluidStack;

public class PackagePolymeriser
        extends GeneticMachine.PackageGeneticBase
        implements IMachineInformation {

    public PackagePolymeriser() {
        super("polymeriser", 58819);
    }

    @Override
    public void createMachine(final Machine machine) {
        new ComponentGeneticGUI(machine, GeneticsGUI.POLYMERISER);

        ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        // Gold catalyst
        InventorySlot slotGold = inventory.addSlot(
                Polymeriser.SLOT_GOLD,
                getSlotRL("catalyst")
        );

        slotGold.setValidator(
                new dragonshoard.arboretum.core.machines.inventory.SlotValidator.Item(
                        new ItemStack(Items.GOLD_NUGGET),
                        dragonshoard.arboretum.genetics.modules.ModuleMachine.getSpriteNugget()
                )
        );
        slotGold.forbidExtraction();

        // Serum processing slot
        InventorySlot slotSerum = inventory.addSlot(
                Polymeriser.SLOT_SERUM,
                getSlotRL("process")
        );

        slotSerum.setValidator(new SlotValidatorUnfilledSerum());
        slotSerum.forbidInteraction();
        slotSerum.setReadOnly();

        // Serum reserve slots
        for (InventorySlot slot : inventory.addSlotArray(
                Polymeriser.SLOT_SERUM_RESERVE,
                getSlotRL("input")
        )) {
            slot.setValidator(new SlotValidatorUnfilledSerum());
            slot.forbidExtraction();
        }

        // Finished serum slots
        for (InventorySlot slot : inventory.addSlotArray(
                Polymeriser.SLOT_SERUM_FINISHED,
                getSlotRL("output")
        )) {
            slot.setReadOnly();
        }

        // Inventory transfers
        ComponentInventoryTransfer transfer =
                new ComponentInventoryTransfer(machine);

        transfer.addRestock(
                Polymeriser.SLOT_SERUM_RESERVE,
                Polymeriser.SLOT_SERUM,
                1
        );

        transfer.addStorage(
                Polymeriser.SLOT_SERUM,
                Polymeriser.SLOT_SERUM_FINISHED,
                stack -> !stack.isDamaged()
        );

        // Fluid tanks
        ComponentTankContainer tank =
                new ComponentTankContainer(machine);

        tank.addTank(
                Polymeriser.TANK_BACTERIA,
                "input",
                1000
        ).setValidator(new BacteriaTankValidator());

        tank.addTank(
                Polymeriser.TANK_DNA,
                "input",
                1000
        ).setValidator(new DnaTankValidator());

        new ComponentChargedSlots(machine).addCharge(1);
        new ComponentPowerReceptor(machine, 8000);

        new PolymeriserLogic(machine);
        new PolymeriserFX(machine);
    }

    private static class BacteriaTankValidator extends TankValidator {

        @Override
        public boolean isValid(final FluidStack stack) {
            return !stack.isEmpty()
                    && GeneticLiquid.BacteriaPoly.get(1).isFluidEqual(stack);
        }

        @Override
        public String getTooltip() {
            return GeneticLiquid.BacteriaPoly.get(1)
                    .getDisplayName()
                    .getString();
        }
    }

    private static class DnaTankValidator extends TankValidator {

        @Override
        public boolean isValid(final FluidStack stack) {
            return !stack.isEmpty()
                    && GeneticLiquid.RawDNA.get(1).isFluidEqual(stack);
        }

        @Override
        public String getTooltip() {
            return GeneticLiquid.RawDNA.get(1)
                    .getDisplayName()
                    .getString();
        }
    }
}
