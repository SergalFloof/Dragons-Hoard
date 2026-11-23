
package dragonshoard.binnie.extratrees.machines.brewery;

import dragonshoard.binnie.extratrees.gui.ExtraTreesGUID;
import dragonshoard.binnie.extratrees.machines.ExtraTreeMachine;
import dragonshoard.binnie.extratrees.machines.brewery.window.SlotValidatorBreweryGrain;
import dragonshoard.binnie.extratrees.machines.brewery.window.SlotValidatorBreweryIngredient;
import dragonshoard.binnie.extratrees.machines.brewery.window.SlotValidatorBreweryYeast;
import dragonshoard.binnie.extratrees.machines.brewery.window.TankValidatorFermentInput;
import dragonshoard.binnie.extratrees.machines.brewery.window.TankValidatorFermentOutput;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.inventory.ComponentTankContainer;
import dragonshoard.forestry.core.machines.inventory.InventorySlot;
import dragonshoard.forestry.core.machines.inventory.TankSlot;
import dragonshoard.forestry.core.machines.power.ComponentPowerReceptor;

import net.minecraft.resources.ResourceLocation;

public class BreweryMachine extends ExtraTreeMachine.PackageExtraTreeMachine
        implements IMachineInformation {

    public static final int TANK_INPUT = 0;
    public static final int TANK_OUTPUT = 1;

    public static final int[] SLOT_RECIPE_GRAINS = {0, 1, 2};
    public static final int SLOT_RECIPE_INPUT = 3;
    public static final int SLOT_YEAST = 4;

    public static final int[] SLOTS_INVENTORY = {
            5, 6, 7, 8, 9, 10, 11, 12, 13
    };

    public BreweryMachine() {
        super("brewery");
    }

    @Override
    public void createMachine(final Machine machine) {
        new ExtraTreeMachine.ComponentExtraTreeGUI(
                machine,
                ExtraTreesGUID.BREWERY
        );

        final ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        for (final InventorySlot slot : inventory.addSlotArray(
                SLOT_RECIPE_GRAINS,
                new ResourceLocation(
                        Constants.CORE_MOD_ID,
                        "gui.slot.grain"
                )
        )) {
            slot.setValidator(new SlotValidatorBreweryGrain());
            slot.setType(InventorySlot.Type.Recipe);
        }

        for (final InventorySlot slot : inventory.addSlotArray(
                SLOTS_INVENTORY,
                new ResourceLocation(
                        Constants.CORE_MOD_ID,
                        "gui.slot.inventory"
                )
        )) {
            slot.forbidExtraction();
        }

        final InventorySlot yeast = inventory.addSlot(
                SLOT_YEAST,
                getSlotRL("yeast")
        );

        yeast.setValidator(new SlotValidatorBreweryYeast());
        yeast.setType(InventorySlot.Type.Recipe);

        final InventorySlot ingredient = inventory.addSlot(
                SLOT_RECIPE_INPUT,
                getSlotRL("ingredient")
        );

        ingredient.setValidator(new SlotValidatorBreweryIngredient());
        ingredient.setType(InventorySlot.Type.Recipe);

        final ComponentTankContainer tanks =
                new ComponentTankContainer(machine);

        final TankSlot input = tanks.addTank(
                TANK_INPUT,
                "input",
                5000
        );

        input.setValidator(new TankValidatorFermentInput());
        input.forbidExtraction();

        final TankSlot output = tanks.addTank(
                TANK_OUTPUT,
                "output",
                5000
        );

        output.setValidator(new TankValidatorFermentOutput());
        output.setReadOnly();

        new ComponentPowerReceptor(machine);
        new BreweryLogic(machine);
    }
}
