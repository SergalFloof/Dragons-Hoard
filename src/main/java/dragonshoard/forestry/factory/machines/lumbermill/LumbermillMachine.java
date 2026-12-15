
package dragonshoard.forestry.factory.machines.lumbermill;

import dragonshoard.forestry.factory.FactoryMachine;
import dragonshoard.forestry.factory.gui.FactoryGUI;
import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.inventory.ComponentTankContainer;
import dragonshoard.forestry.core.machines.inventory.InventorySlot;
import dragonshoard.forestry.core.machines.inventory.TankSlot;
import dragonshoard.forestry.core.machines.inventory.TankValidator;
import dragonshoard.forestry.core.machines.power.ComponentPowerReceptor;
import dragonshoard.forestry.factory.machines.ComponentFactoryGUI;
import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.factory.recipes.LumbermillRecipeManager;
import dragonshoard.forestry.factory.recipes.LumbermillRecipeManager;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

public class LumbermillMachine
extends FactoryMachine.PackageFactoryMachine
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
    	new ComponentFactoryGUI(machine, FactoryGUI.LUMBERMILL);

        final ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        final InventorySlot slotLog =
                inventory.addSlot(SLOT_LOG, getSlotRL("input"));

        slotLog.setValidator(new SlotValidator.Custom(
                stack -> LumbermillRecipeManager.isLogItem(stack)
                        || !LumbermillRecipeManager.getPlankProduct(
                                stack,
                                machine.getWorld()
                        ).isEmpty(),
                Translator.translateToLocal(
                        "dragonshoard.forestry.machine.lumbermill.tooltips.logs"
                ),
                ManagerMachine.getSpriteBlock()
        ));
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
                new TankValidator.Basic(Fluids.WATER)
        );

        new ComponentPowerReceptor(machine);
        new LumbermillLogic(machine);
    }
}
