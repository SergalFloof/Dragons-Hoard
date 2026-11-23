
package dragonshoard.binnie.extratrees.machines.fruitpress;

import dragonshoard.binnie.extratrees.gui.ExtraTreesGUID;
import dragonshoard.binnie.extratrees.machines.ExtraTreeMachine;
import dragonshoard.binnie.extratrees.machines.fruitpress.window.SlotValidatorSqueezable;

import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.inventory.ComponentInventoryTransfer;
import dragonshoard.forestry.core.machines.inventory.ComponentTankContainer;
import dragonshoard.forestry.core.machines.inventory.InventorySlot;
import dragonshoard.forestry.core.machines.power.ComponentPowerReceptor;

public class FruitPressMachine
        extends ExtraTreeMachine.PackageExtraTreeMachine
        implements IMachineInformation {

    public static final int SLOT_FRUIT = 0;
    public static final int SLOT_CURRENT = 1;

    public static final int TANK_OUTPUT = 0;
    public static final int TANK_OUTPUT_CAPACITY = 5000;

    public FruitPressMachine() {
        super("press");
    }

    @Override
    public void createMachine(final Machine machine) {
        new ExtraTreeMachine.ComponentExtraTreeGUI(
                machine,
                ExtraTreesGUID.PRESS
        );

        final ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        final InventorySlot input = inventory.addSlot(
                SLOT_FRUIT,
                getSlotRL("input")
        );

        input.setValidator(new SlotValidatorSqueezable());
        input.forbidExtraction();

        final InventorySlot process = inventory.addSlot(
                SLOT_CURRENT,
                getSlotRL("process")
        );

        process.setValidator(new SlotValidatorSqueezable());
        process.forbidInteraction();

        final ComponentTankContainer tanks =
                new ComponentTankContainer(machine);

        tanks.addTank(
                TANK_OUTPUT,
                "output",
                TANK_OUTPUT_CAPACITY
        ).setReadOnly();

        new ComponentPowerReceptor(machine);

        new ComponentInventoryTransfer(machine)
                .addRestock(
                        new int[]{SLOT_FRUIT},
                        SLOT_CURRENT,
                        1
                );

        new FruitPressLogic(machine);
    }
}
