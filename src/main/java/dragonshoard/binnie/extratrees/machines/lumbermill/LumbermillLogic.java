
package dragonshoard.binnie.extratrees.machines.lumbermill;

import dragonshoard.binnie.extratrees.items.ExtraTreeItems;
import dragonshoard.binnie.extratrees.machines.ExtraTreesErrorCode;
import dragonshoard.binnie.extratrees.machines.lumbermill.recipes.LumbermillRecipeManager;

import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.MachineUtil;
import dragonshoard.forestry.core.machines.errors.ErrorState;
import dragonshoard.forestry.core.machines.power.ComponentProcessSetCost;
import dragonshoard.forestry.core.machines.power.IProcess;

import net.minecraft.world.item.ItemStack;

public class LumbermillLogic extends ComponentProcessSetCost implements IProcess {

    public static final int PROCESS_ENERGY = 900;
    public static final int PROCESS_LENGTH = 30;
    public static final int WATER_PER_TICK = 10;

    public LumbermillLogic(final Machine machine) {
        super(machine, PROCESS_ENERGY, PROCESS_LENGTH);
    }

    @Override
    public ErrorState canWork() {
        final MachineUtil util = getUtil();
        final ItemStack logStack =
                util.getStack(LumbermillMachine.SLOT_LOG);

        if (logStack.isEmpty()) {
            return new ErrorState(
                    ExtraTreesErrorCode.LUMBERMILL_NO_WOOD,
                    LumbermillMachine.SLOT_LOG
            );
        }

        final ItemStack plankResult =
                LumbermillRecipeManager.getPlankProduct(
                        logStack,
                        util.getWorld()
                );

        if (!util.isSlotEmpty(LumbermillMachine.SLOT_PLANKS)
                && !plankResult.isEmpty()) {

            final ItemStack currentPlank =
                    util.getStack(LumbermillMachine.SLOT_PLANKS);

            if (!ItemStack.isSameItemSameTags(plankResult, currentPlank)
                    || plankResult.getCount() + currentPlank.getCount()
                    > currentPlank.getMaxStackSize()) {

                return new ErrorState(
                        ExtraTreesErrorCode.LUMBERMILL_NO_SPACE_PLANKS,
                        new int[]{LumbermillMachine.SLOT_PLANKS}
                );
            }
        }

        if (!util.isSlotEmpty(LumbermillMachine.SLOT_BARK)) {
            final ItemStack itemStack =
                    util.getStack(LumbermillMachine.SLOT_BARK);

            if (itemStack.getCount() + 2 > itemStack.getMaxStackSize()) {
                return new ErrorState(
                        ExtraTreesErrorCode.LUMBERMILL_NO_SPACE_BARK,
                        new int[]{LumbermillMachine.SLOT_BARK}
                );
            }
        }

        if (!util.isSlotEmpty(LumbermillMachine.SLOT_SAWDUST)) {
            final ItemStack itemStack =
                    util.getStack(LumbermillMachine.SLOT_SAWDUST);

            if (itemStack.getCount() + 2 > itemStack.getMaxStackSize()) {
                return new ErrorState(
                        ExtraTreesErrorCode.LUMBERMILL_NO_SPACE_SAW_DUST,
                        new int[]{LumbermillMachine.SLOT_SAWDUST}
                );
            }
        }

        return super.canWork();
    }

    @Override
    public ErrorState canProgress() {
        if (!getUtil().liquidInTank(LumbermillMachine.TANK_WATER, 5)) {
            return new ErrorState(
                    ExtraTreesErrorCode.LUMBERMILL_INSUFFICIENT_WATER,
                    LumbermillMachine.TANK_WATER
            );
        }

        return super.canProgress();
    }

    @Override
    protected void onFinishTask() {
        final MachineUtil util = getUtil();
        final ItemStack logStack =
                util.getStack(LumbermillMachine.SLOT_LOG);

        final ItemStack result =
                LumbermillRecipeManager.getPlankProduct(
                        logStack,
                        util.getWorld()
                );

        if (result.isEmpty()) {
            return;
        }

        util.addStack(LumbermillMachine.SLOT_PLANKS, result);
        util.addStack(
                LumbermillMachine.SLOT_SAWDUST,
                ExtraTreeItems.SAWDUST.get(2)
        );
        util.addStack(
                LumbermillMachine.SLOT_BARK,
                ExtraTreeItems.Bark.get(2)
        );

        util.decreaseStack(LumbermillMachine.SLOT_LOG, 1);
    }

    @Override
    protected void onTickTask() {
        getUtil().drainTank(
                LumbermillMachine.TANK_WATER,
                WATER_PER_TICK
        );
    }
}
