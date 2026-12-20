
package dragonshoard.arboretum.factory.machines.lumbermill;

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
import dragonshoard.arboretum.factory.recipes.LumbermillRecipeManager;
import dragonshoard.core.util.Translator;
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
                        "dragonshoard.arboretum.machine.lumbermill.tooltips.logs"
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
