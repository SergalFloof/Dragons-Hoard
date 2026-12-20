
package dragonshoard.arboretum.genetics.machine.analyser;

import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.errors.ErrorState;
import dragonshoard.arboretum.core.machines.power.ComponentProcessSetCost;
import dragonshoard.arboretum.core.machines.power.IProcess;
import dragonshoard.arboretum.genetics.config.ConfigurationMain;
import dragonshoard.arboretum.genetics.machine.GeneticsErrorCode;
import net.minecraft.world.item.ItemStack;

public class AnalyserLogic extends ComponentProcessSetCost implements IProcess {

    private static final float DYE_PER_TICK = 0.002f;

    public AnalyserLogic(final Machine machine) {
        super(
                machine,
                ConfigurationMain.analyserEnergy.get(),
                ConfigurationMain.analyserTime.get()
        );
    }

    @Override
    public ErrorState canWork() {
        if (this.getUtil().isSlotEmpty(Analyser.SLOT_TARGET)) {
            return new ErrorState(
                    GeneticsErrorCode.ANALYSER_NO_ITEM,
                    Analyser.SLOT_TARGET
            );
        }

        final boolean analysed = ManagerGenetics.isAnalysed(
                this.getUtil().getStack(Analyser.SLOT_TARGET)
        );

        if (analysed) {
            return new ErrorState(
                    GeneticsErrorCode.ANALYSER_ALREADY_ANALYSED,
                    Analyser.SLOT_TARGET
            );
        }

        return super.canWork();
    }

    @Override
    public ErrorState canProgress() {
        if (getMachine().getOwner() == null) {
            return new ErrorState(
                    GeneticsErrorCode.NO_OWNER,
                    Analyser.SLOT_TARGET
            );
        }

        if (this.getUtil().getSlotCharge(Analyser.SLOT_DYE) == 0.0f) {
            return new ErrorState(
                    GeneticsErrorCode.ANALYSER_INSUFFICIENT_DYE,
                    new int[]{Analyser.SLOT_DYE}
            );
        }

        return super.canProgress();
    }

    @Override
    protected void onFinishTask() {
        super.onFinishTask();

        ItemStack itemStack =
                this.getUtil().getStack(Analyser.SLOT_TARGET);

        itemStack = ManagerGenetics.analyse(
                itemStack,
                getMachine().getWorld(),
                getMachine().getOwner()
        );

        this.getUtil().setStack(Analyser.SLOT_TARGET, itemStack);
    }

    @Override
    protected void onTickTask() {
        this.getUtil().useCharge(
                Analyser.SLOT_DYE,
                DYE_PER_TICK
        );
    }
}
