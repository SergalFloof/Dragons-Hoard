
package dragonshoard.forestry.factory.machines.fruitpress;

import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.inventory.ComponentInventoryTransfer;
import dragonshoard.forestry.core.machines.inventory.ComponentTankContainer;
import dragonshoard.forestry.core.machines.inventory.InventorySlot;
import dragonshoard.forestry.core.machines.power.ComponentPowerReceptor;
import dragonshoard.forestry.factory.machines.ComponentFactoryGUI;
import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.factory.recipes.FruitPressRecipeManager;
import dragonshoard.forestry.factory.FactoryMachine;
import dragonshoard.forestry.factory.gui.FactoryGUI;

public class FruitPressMachine
extends FactoryMachine.PackageFactoryMachine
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
    	new ComponentFactoryGUI(machine, FactoryGUI.PRESS);

        final ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        final InventorySlot input = inventory.addSlot(
                SLOT_FRUIT,
                getSlotRL("input")
        );

        input.setValidator(new SlotValidator.Custom(
                FruitPressRecipeManager::isInput,
                Translator.translateToLocal(
                        "dragonshoard.forestry.machine.press.tooltips.fruit"
                ),
                ManagerMachine.getSpriteBlock()
        ));
        input.forbidExtraction();

        final InventorySlot process = inventory.addSlot(
                SLOT_CURRENT,
                getSlotRL("process")
        );

        process.setValidator(new SlotValidator.Custom(
                FruitPressRecipeManager::isInput,
                Translator.translateToLocal(
                        "dragonshoard.forestry.machine.press.tooltips.fruit"
                ),
                ManagerMachine.getSpriteBlock()
        ));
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
