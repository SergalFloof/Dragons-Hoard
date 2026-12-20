
package dragonshoard.arboretum.genetics.machine.sequencer;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.errors.ErrorState;
import dragonshoard.arboretum.core.machines.power.ComponentProcess;
import dragonshoard.arboretum.core.machines.power.IProcess;
import dragonshoard.arboretum.genetics.config.ConfigurationMain;
import dragonshoard.arboretum.genetics.genetics.GeneTracker;
import dragonshoard.arboretum.genetics.genetics.SequencerItem;
import dragonshoard.arboretum.genetics.item.GeneticsItems;
import dragonshoard.arboretum.genetics.machine.GeneticsErrorCode;
import net.minecraft.world.item.ItemStack;

public class SequencerLogic extends ComponentProcess implements IProcess {

    public SequencerLogic(final Machine machine) {
        super(machine);
    }

    public static float getSequenceStrength(final ItemStack stack) {
        if (stack.isEmpty()) {
            return 1.0F;
        }

        final float multiplier =
                1.0F - stack.getDamageValue() % 6 / 5.0F;

        return 1.0F - multiplier * multiplier * 0.75F;
    }

    @Override
    public int getProcessLength() {
        final ItemStack stack =
                this.getUtil().getStack(Sequencer.SLOT_TARGET);

        return (int) (
                ConfigurationMain.sequencerTimeMultiplier.get()
                        * getSequenceStrength(stack)
        );
    }

    @Override
    public int getProcessEnergy() {
        return this.getProcessLength()
                * ConfigurationMain.sequencerEnergyMultiplier.get();
    }

    @Override
    public ErrorState canWork() {
        if (this.getUtil().isSlotEmpty(Sequencer.SLOT_TARGET)) {
            return new ErrorState(
                    GeneticsErrorCode.SEQUENCER_NO_DNA,
                    5
            );
        }

        return super.canWork();
    }

    @Override
    public ErrorState canProgress() {
        if (this.getMachine().getOwner() == null) {
            return new ErrorState(GeneticsErrorCode.NO_OWNER);
        }

        if (this.getUtil().getSlotCharge(Sequencer.SLOT_DYE) == 0.0F) {
            return new ErrorState(
                    GeneticsErrorCode.SEQUENCER_INSUFFICIENT_DYE,
                    Sequencer.SLOT_DYE
            );
        }

        final ItemStack stackDone =
                this.getUtil().getStack(Sequencer.SLOT_DONE);

        if (!stackDone.isEmpty() && stackDone.getCount() >= 64) {
            return new ErrorState(
                    GeneticsErrorCode.SEQUENCER_NO_SPACE,
                    new int[]{Sequencer.SLOT_DONE}
            );
        }

        return super.canProgress();
    }

    @Override
    protected void onStartTask() {
        super.onStartTask();

        final ItemStack item =
                this.getUtil().getStack(Sequencer.SLOT_TARGET);

        if (!item.isEmpty()) {
            final SequencerItem sequencerItem =
                    SequencerItem.create(item);

            if (sequencerItem != null) {
                final int sequence = sequencerItem.getSequenced();

                if (sequence != 0) {
                    this.setProgress(sequence);
                }
            }
        }
    }

    @Override
    protected void onFinishTask() {
        super.onFinishTask();

        this.updateSequence();

        final ItemStack stack =
                this.getUtil().getStack(Sequencer.SLOT_TARGET);

        Preconditions.checkState(!stack.isEmpty());

        final SequencerItem sequencerItem =
                SequencerItem.create(stack);

        Preconditions.checkState(sequencerItem != null);

        if (this.getMachine().getWorld()
                instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            GeneTracker.getTracker(
                    serverLevel,
                    this.getMachine().getOwner()
            ).registerGene(sequencerItem.getGene());
        }

        this.getUtil().decreaseStack(Sequencer.SLOT_TARGET, 1);

        if (this.getUtil().getStack(Sequencer.SLOT_DONE).isEmpty()) {
            this.getUtil().setStack(
                    Sequencer.SLOT_DONE,
                    GeneticsItems.EmptySequencer.get(1)
            );
        } else {
            this.getUtil().decreaseStack(Sequencer.SLOT_DONE, -1);
        }
    }

    @Override
    protected void onTickTask() {
        this.updateSequence();

        this.getUtil().useCharge(
                Sequencer.SLOT_DYE,
                0.4F * this.getProgressPerTick() / 100.0F
        );
    }

    private void updateSequence() {
        final int progress = (int) this.getProgress();

        final ItemStack item =
                this.getUtil().getStack(Sequencer.SLOT_TARGET);

        Preconditions.checkState(!item.isEmpty());

        final SequencerItem sequencerItem =
                SequencerItem.create(item);

        Preconditions.checkState(sequencerItem != null);

        final int sequence = sequencerItem.getSequenced();

        if (progress != sequence) {
            sequencerItem.setSequenced(progress);
            sequencerItem.writeToItem(item);
        }
    }
}
