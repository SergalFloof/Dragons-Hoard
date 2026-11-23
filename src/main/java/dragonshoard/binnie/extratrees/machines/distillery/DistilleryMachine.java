
package dragonshoard.binnie.extratrees.machines.distillery;

import dragonshoard.binnie.extratrees.gui.ExtraTreesGUID;
import dragonshoard.binnie.extratrees.machines.ExtraTreeMachine;
import dragonshoard.binnie.extratrees.machines.distillery.window.TankValidatorDistilleryInput;
import dragonshoard.binnie.extratrees.machines.distillery.window.TankValidatorDistilleryOutput;

import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.inventory.ComponentTankContainer;
import dragonshoard.forestry.core.machines.inventory.TankSlot;
import dragonshoard.forestry.core.machines.power.ComponentPowerReceptor;

public class DistilleryMachine
        extends ExtraTreeMachine.PackageExtraTreeMachine
        implements IMachineInformation {

    public static final int TANK_INPUT = 0;
    public static final int TANK_OUTPUT = 1;

    public DistilleryMachine() {
        super("distillery");
    }

    @Override
    public void createMachine(final Machine machine) {
        new ExtraTreeMachine.ComponentExtraTreeGUI(
                machine,
                ExtraTreesGUID.DISTILLERY
        );

        new ComponentInventorySlots(machine);

        final ComponentTankContainer tanks =
                new ComponentTankContainer(machine);

        final TankSlot input = tanks.addTank(
                TANK_INPUT,
                "input",
                5000
        );

        input.setValidator(new TankValidatorDistilleryInput());
        input.forbidExtraction();

        final TankSlot output = tanks.addTank(
                TANK_OUTPUT,
                "output",
                5000
        );

        output.setValidator(new TankValidatorDistilleryOutput());
        output.setReadOnly();

        new ComponentPowerReceptor(machine);
        new DistilleryLogic(machine);
    }
}
