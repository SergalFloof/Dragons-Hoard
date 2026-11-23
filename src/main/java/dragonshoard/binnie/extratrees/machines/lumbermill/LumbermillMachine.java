
package dragonshoard.binnie.extratrees.machines.lumbermill;

import dragonshoard.binnie.extratrees.gui.ExtraTreesGUID;
import dragonshoard.binnie.extratrees.machines.ExtraTreeMachine;
import dragonshoard.binnie.extratrees.machines.lumbermill.window.SlotValidatorLog;

import dragonshoard.forestry.core.fluids.ManagerLiquid;
import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.inventory.ComponentTankContainer;
import dragonshoard.forestry.core.machines.inventory.InventorySlot;
import dragonshoard.forestry.core.machines.inventory.TankSlot;
import dragonshoard.forestry.core.machines.inventory.TankValidator;
import dragonshoard.forestry.core.machines.power.ComponentPowerReceptor;

public class LumbermillMachine extends ExtraTreeMachine.PackageExtraTreeMachine
        implements IMachineInformation {

    public static final int SLOT_LOG = 0;
    public static final int SLOT_PLANKS = 1;
    public static final int SLOT_BARK = 2;
    public static final int SLOT_SAWDUST = 3;

    public static final int TANK_WATER = 0;
    public static final int TANK_WATER_CAPACITY = 10000;

    public LumbermillMachine() {
        super("lumbermill");
    }

    @Override
    public void createMachine(final Machine machine) {
        new ExtraTreeMachine.ComponentExtraTreeGUI(
                machine,
                ExtraTreesGUID.LUMBERMILL
        );

        final ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        final InventorySlot slotLog =
                inventory.addSlot(SLOT_LOG, getSlotRL("input"));

        slotLog.setValidator(new SlotValidatorLog(machine.getWorld()));
        slotLog.forbidExtraction();

        inventory.addSlot(SLOT_PLANKS, getSlotRL("output"))
                .setReadOnly();

        inventory.addSlot(SLOT_BARK, getSlotRL("byproduct"))
                .setReadOnly();

        inventory.addSlot(SLOT_SAWDUST, getSlotRL("byproduct"))
                .setReadOnly();

        final ComponentTankContainer tanks =
                new ComponentTankContainer(machine);

        final TankSlot tankWater =
                tanks.addTank(TANK_WATER, "input", TANK_WATER_CAPACITY);

        tankWater.setValidator(
                new TankValidator.Basic(ManagerLiquid.WATER)
        );

        new ComponentPowerReceptor(machine);
        new LumbermillLogic(machine);
    }
}
