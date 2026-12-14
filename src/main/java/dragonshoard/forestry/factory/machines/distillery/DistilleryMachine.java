
package dragonshoard.forestry.factory.machines.distillery;

import dragonshoard.forestry.factory.FactoryMachine;
import dragonshoard.forestry.factory.gui.FactoryGUI;
import dragonshoard.forestry.factory.machines.ComponentFactoryGUI;
import dragonshoard.forestry.core.machines.inventory.TankValidator;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.factory.recipes.DistilleryRecipeManager;
import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.inventory.ComponentTankContainer;
import dragonshoard.forestry.core.machines.inventory.TankSlot;
import dragonshoard.forestry.core.machines.power.ComponentPowerReceptor;

public class DistilleryMachine
extends FactoryMachine.PackageFactoryMachine
        implements IMachineInformation {

    public static final int TANK_INPUT = 0;
    public static final int TANK_OUTPUT = 1;

    public DistilleryMachine() {
        super("distillery");
    }

    @Override
    public void createMachine(final Machine machine) {
    	new ComponentFactoryGUI(machine, FactoryGUI.DISTILLERY);

        new ComponentInventorySlots(machine);

        final ComponentTankContainer tanks =
                new ComponentTankContainer(machine);

        final TankSlot input = tanks.addTank(
                TANK_INPUT,
                "input",
                5000
        );

        input.setValidator(new TankValidator.Custom(
                DistilleryRecipeManager::isValidInputLiquid,
                Translator.translateToLocal("dragonshoard.forestry.machine.distillery.tooltips.tank.distillable")
        ));
        input.forbidExtraction();

        final TankSlot output = tanks.addTank(
                TANK_OUTPUT,
                "output",
                5000
        );

        output.setValidator(new TankValidator.Custom(
                DistilleryRecipeManager::isValidOutputLiquid,
                Translator.translateToLocal("dragonshoard.forestry.machine.distillery.tooltips.tank.distilled")
        ));
        output.setReadOnly();

        new ComponentPowerReceptor(machine);
        new DistilleryLogic(machine);
    }
}
