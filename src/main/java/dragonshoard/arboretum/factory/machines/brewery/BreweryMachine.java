
package dragonshoard.arboretum.factory.machines.brewery;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.minecraft.IMachineInformation;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.ManagerMachine;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.arboretum.core.machines.inventory.ComponentTankContainer;
import dragonshoard.arboretum.core.machines.inventory.InventorySlot;
import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.arboretum.core.machines.inventory.TankSlot;
import dragonshoard.arboretum.core.machines.inventory.TankValidator;
import dragonshoard.arboretum.core.machines.power.ComponentPowerReceptor;
import dragonshoard.arboretum.factory.FactoryMachine;
import dragonshoard.arboretum.factory.gui.FactoryGUI;
import dragonshoard.arboretum.factory.machines.ComponentFactoryGUI;
import dragonshoard.arboretum.factory.recipes.BreweryRecipeManager;
import dragonshoard.core.util.Translator;
import net.minecraft.resources.ResourceLocation;

public class BreweryMachine extends FactoryMachine.PackageFactoryMachine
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
    	new ComponentFactoryGUI(machine, FactoryGUI.BREWERY);

        final ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        for (final InventorySlot slot : inventory.addSlotArray(
                SLOT_RECIPE_GRAINS,
                new ResourceLocation(
                        Constants.ASSETS,
                        "gui.slot.grain"
                )
        )) {
            slot.setValidator(new SlotValidator.Custom(
                    BreweryRecipeManager::isValidGrain,
                    Translator.translateToLocal("dragonshoard.arboretum.machine.brewery.tooltips.slot.grain"),
                    ManagerMachine.getSpriteBlock()
            ));
            slot.setType(InventorySlot.Type.Recipe);
        }

        for (final InventorySlot slot : inventory.addSlotArray(
                SLOTS_INVENTORY,
                new ResourceLocation(
                        Constants.ASSETS,
                        "gui.slot.inventory"
                )
        )) {
            slot.forbidExtraction();
        }

        final InventorySlot yeast = inventory.addSlot(
                SLOT_YEAST,
                getSlotRL("yeast")
        );

        yeast.setValidator(new SlotValidator.Custom(
                BreweryRecipeManager::isValidYeast,
                Translator.translateToLocal("dragonshoard.arboretum.machine.brewery.tooltips.slot.yeast"),
                ManagerMachine.getSpriteBlock()
        ));
        yeast.setType(InventorySlot.Type.Recipe);

        final InventorySlot ingredient = inventory.addSlot(
                SLOT_RECIPE_INPUT,
                getSlotRL("ingredient")
        );

        ingredient.setValidator(new SlotValidator.Custom(
                BreweryRecipeManager::isValidIngredient,
                Translator.translateToLocal("dragonshoard.arboretum.machine.brewery.tooltips.slot.ingredient"),
                ManagerMachine.getSpriteBlock()
        ));
        ingredient.setType(InventorySlot.Type.Recipe);

        final ComponentTankContainer tanks =
                new ComponentTankContainer(machine);

        final TankSlot input = tanks.addTank(
                TANK_INPUT,
                "input",
                5000
        );

        input.setValidator(new TankValidator.Custom(
                BreweryRecipeManager::isValidInputLiquid,
                Translator.translateToLocal("dragonshoard.arboretum.machine.brewery.tooltips.tank.fermentable")
        ));
        input.forbidExtraction();

        final TankSlot output = tanks.addTank(
                TANK_OUTPUT,
                "output",
                5000
        );

        output.setValidator(new TankValidator.Custom(
                BreweryRecipeManager::isValidOutputLiquid,
                Translator.translateToLocal("dragonshoard.arboretum.machine.brewery.tooltips.tank.fermented")
        ));
        output.setReadOnly();

        new ComponentPowerReceptor(machine);
        new BreweryLogic(machine);
    }
}
