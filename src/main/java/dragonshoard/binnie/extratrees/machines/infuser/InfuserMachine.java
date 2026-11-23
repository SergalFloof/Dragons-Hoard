
package dragonshoard.binnie.extratrees.machines.infuser;

import dragonshoard.binnie.extratrees.gui.ExtraTreesGUID;
import dragonshoard.binnie.extratrees.machines.ExtraTreeMachine;

import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.inventory.ComponentTankContainer;
import dragonshoard.forestry.core.machines.inventory.TankSlot;
import dragonshoard.forestry.core.machines.power.ComponentPowerReceptor;

public class InfuserMachine
        extends ExtraTreeMachine.PackageExtraTreeMachine
        implements IMachineInformation {

    public InfuserMachine() {
        super("infuser");
    }

    @Override
    public void createMachine(final Machine machine) {
        new ExtraTreeMachine.ComponentExtraTreeGUI(
                machine,
                ExtraTreesGUID.INFUSER
        );

        new ComponentInventorySlots(machine);

        final ComponentTankContainer tanks =
                new ComponentTankContainer(machine);

        final TankSlot input = tanks.addTank(
                Infuser.TANK_INPUT,
                "input",
                5000
        );

        input.setValidator(new TankValidatorInfuserInput());
        input.forbidExtraction();

        final TankSlot output = tanks.addTank(
                Infuser.TANK_OUTPUT,
                "output",
                5000
        );

        output.setValidator(new TankValidatorInfuserOutput());
        output.setReadOnly();

        new ComponentPowerReceptor(machine);
        new InfuserLogic(machine);
    }
}
