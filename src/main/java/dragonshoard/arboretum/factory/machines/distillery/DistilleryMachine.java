
package dragonshoard.arboretum.factory.machines.distillery;

import dragonshoard.arboretum.core.gui.minecraft.IMachineInformation;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.arboretum.core.machines.inventory.ComponentTankContainer;
import dragonshoard.arboretum.core.machines.inventory.TankSlot;
import dragonshoard.arboretum.core.machines.inventory.TankValidator;
import dragonshoard.arboretum.core.machines.power.ComponentPowerReceptor;
import dragonshoard.arboretum.factory.FactoryMachine;
import dragonshoard.arboretum.factory.gui.FactoryGUI;
import dragonshoard.arboretum.factory.machines.ComponentFactoryGUI;
import dragonshoard.arboretum.factory.recipes.DistilleryRecipeManager;
import dragonshoard.core.util.Translator;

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
                Translator.translateToLocal("dragonshoard.arboretum.machine.distillery.tooltips.tank.distillable")
        ));
        input.forbidExtraction();

        final TankSlot output = tanks.addTank(
                TANK_OUTPUT,
                "output",
                5000
        );

        output.setValidator(new TankValidator.Custom(
                DistilleryRecipeManager::isValidOutputLiquid,
                Translator.translateToLocal("dragonshoard.arboretum.machine.distillery.tooltips.tank.distilled")
        ));
        output.setReadOnly();

        new ComponentPowerReceptor(machine);
        new DistilleryLogic(machine);
    }
}
