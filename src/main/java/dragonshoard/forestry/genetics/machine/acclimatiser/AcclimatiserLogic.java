
package dragonshoard.forestry.genetics.machine.acclimatiser;

import dragonshoard.forestry.core.machines.IMachine;
import dragonshoard.forestry.core.machines.MachineUtil;
import dragonshoard.forestry.core.machines.errors.ErrorState;
import dragonshoard.forestry.core.machines.power.ComponentProcessIndefinate;
import dragonshoard.forestry.genetics.config.ConfigurationMain;
import dragonshoard.forestry.genetics.machine.GeneticsErrorCode;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class AcclimatiserLogic extends ComponentProcessIndefinate {

    public AcclimatiserLogic(final IMachine machine) {
        super(machine, ConfigurationMain.acclimatiserEnergy);
    }

    @Override
    public ErrorState canWork() {
        final MachineUtil machineUtil = getUtil();

        if (machineUtil.getStack(Acclimatiser.SLOT_TARGET).isEmpty()) {
            return new ErrorState(
                    GeneticsErrorCode.NO_INDIVIDUAL,
                    Acclimatiser.SLOT_TARGET
            );
        }

        if (machineUtil.getNonEmptyStacks(
                Acclimatiser.SLOT_ACCLIMATISER
        ).isEmpty()) {
            return new ErrorState(
                    GeneticsErrorCode.ACCLIMATISER_NO_ITEM,
                    Acclimatiser.SLOT_ACCLIMATISER
            );
        }

        return super.canWork();
    }

    @Override
    public ErrorState canProgress() {
        final MachineUtil machineUtil = getUtil();

        if (!Acclimatiser.canAcclimatise(
                machineUtil.getStack(Acclimatiser.SLOT_TARGET),
                machineUtil.getNonEmptyStacks(Acclimatiser.SLOT_ACCLIMATISER)
        )) {
            return new ErrorState(
                    GeneticsErrorCode.ACCLIMATISER_CAN_NOT_WORK,
                    Acclimatiser.SLOT_TARGET
            );
        }

        return super.canProgress();
    }

    @Override
    protected boolean inProgress() {
        return this.canWork() == null;
    }

    @Override
    protected void onTickTask() {
        super.onTickTask();

        if (this.getUtil().getRandom().nextInt(100) == 0) {
            this.attemptAcclimatisation();
        }
    }

    protected void attemptAcclimatisation() {
        final List<ItemStack> acclms = new ArrayList<>();
        final MachineUtil machineUtil = getUtil();

        final ItemStack target =
                machineUtil.getStack(Acclimatiser.SLOT_TARGET);

        if (target.isEmpty()) {
            return;
        }

        for (final ItemStack stack : machineUtil.getNonEmptyStacks(
                Acclimatiser.SLOT_ACCLIMATISER
        )) {
            if (Acclimatiser.canAcclimatise(target, stack)) {
                acclms.add(stack);
            }
        }

        if (acclms.isEmpty()) {
            return;
        }

        final ItemStack acclim = acclms.get(
                machineUtil.getRandom().nextInt(acclms.size())
        );

        final ItemStack acclimated =
                Acclimatiser.acclimatise(target, acclim);

        machineUtil.setStack(Acclimatiser.SLOT_TARGET, acclimated);

        for (final int slot : Acclimatiser.SLOT_ACCLIMATISER) {
            final ItemStack stack = machineUtil.getStack(slot);

            if (!stack.isEmpty()
                    && ItemStack.isSameItemSameTags(stack, acclim)) {
                machineUtil.decreaseStack(slot, 1);
                break;
            }
        }
    }
}
