
package dragonshoard.forestry.genetics.machine.polymeriser;

import com.google.common.base.Preconditions;

import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.errors.ErrorState;
import dragonshoard.forestry.core.machines.power.ComponentProcessSetCost;
import dragonshoard.forestry.core.machines.power.IProcess;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.genetics.config.ConfigurationMain;
import dragonshoard.forestry.genetics.genetics.Engineering;
import dragonshoard.forestry.genetics.machine.GeneticsErrorCode;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;

public class PolymeriserLogic extends ComponentProcessSetCost implements IProcess {

    private static final float CHARGE_PER_PROCESS = 0.4F;

    private float dnaDrain;
    private float bacteriaDrain;

    public PolymeriserLogic(final Machine machine) {
        super(
                machine,
                ConfigurationMain.polymeriserEnergy.get(),
                ConfigurationMain.polymeriserTime.get()
        );

        this.dnaDrain = 0.0F;
        this.bacteriaDrain = 0.0F;
    }

    public static float getDNAPerProcess(final ItemStack serum) {
        return getNumberOfGenes(serum) * 50.0F;
    }

    public static float getBacteriaPerProcess(final ItemStack serum) {
        return 0.2F * getDNAPerProcess(serum);
    }

    private static int getNumberOfGenes(final ItemStack serum) {
        if (serum.isEmpty()) {
            return 1;
        }

        return Engineering.getGenes(serum).length;
    }

    private float getCatalyst() {
        return this.getUtil().getSlotCharge(Polymeriser.SLOT_GOLD) > 0.0F
                ? 0.2F
                : 1.0F;
    }

    @Override
    public int getProcessLength() {
        final ItemStack serum =
                this.getUtil().getStack(Polymeriser.SLOT_SERUM);

        return (int) (
                super.getProcessLength()
                        * getNumberOfGenes(serum)
                        * this.getCatalyst()
        );
    }

    @Override
    public int getProcessEnergy() {
        final ItemStack serum =
                this.getUtil().getStack(Polymeriser.SLOT_SERUM);

        return (int) (
                super.getProcessEnergy()
                        * getNumberOfGenes(serum)
                        * this.getCatalyst()
        );
    }

    @Override
    public void onTickTask() {
        super.onTickTask();

        final ItemStack serum =
                this.getUtil().getStack(Polymeriser.SLOT_SERUM);

        this.getUtil().useCharge(
                Polymeriser.SLOT_GOLD,
                CHARGE_PER_PROCESS * this.getProgressPerTick() / 100.0F
        );

        this.dnaDrain +=
                getDNAPerProcess(serum) * this.getProgressPerTick() / 100.0F;

        this.bacteriaDrain +=
                getBacteriaPerProcess(serum)
                        * this.getProgressPerTick() / 100.0F;

        if (this.dnaDrain >= 1.0F) {
            this.getUtil().drainTank(Polymeriser.TANK_DNA, 1);
            --this.dnaDrain;
        }

        if (this.bacteriaDrain >= 1.0F) {
            this.getUtil().drainTank(Polymeriser.TANK_BACTERIA, 1);
            --this.bacteriaDrain;
        }
    }

    @Override
    public String getTooltip() {
        final ItemStack serum =
                this.getUtil().getStack(Polymeriser.SLOT_SERUM);

        final int geneCount = getNumberOfGenes(serum);

        if (geneCount > 1) {
            return String.format(
                    Translator.translateToLocal(
                            "genetics.machine.polymeriser.tooltips.logic.genes"
                    ),
                    Integer.toString(geneCount)
            );
        }

        return Translator.translateToLocal(
                "genetics.machine.polymeriser.tooltips.logic.gene"
        );
    }

    @Override
    public ErrorState canWork() {
        final ItemStack serumStack =
                this.getUtil().getStack(Polymeriser.SLOT_SERUM);

        if (serumStack.isEmpty()) {
            return new ErrorState(
                    GeneticsErrorCode.POLYMERISER_NO_ITEM,
                    Polymeriser.SLOT_SERUM
            );
        }

        if (!serumStack.isDamaged()) {
            return new ErrorState(
                    GeneticsErrorCode.POLYMERISER_ITEM_FILLED,
                    Polymeriser.SLOT_SERUM
            );
        }

        return super.canWork();
    }

    @Override
    public ErrorState canProgress() {
        final FluidStack bacteria =
                this.getUtil().getFluid(Polymeriser.TANK_BACTERIA);

        if (bacteria == null || bacteria.isEmpty()) {
            return new ErrorState(
                    GeneticsErrorCode.POLYMERISER_INSUFFICIENT_BACTERIA,
                    Polymeriser.TANK_BACTERIA
            );
        }

        final FluidStack dna =
                this.getUtil().getFluid(Polymeriser.TANK_DNA);

        if (dna == null || dna.isEmpty()) {
            return new ErrorState(
                    GeneticsErrorCode.POLYMERISER_INSUFFICIENT_DNA,
                    Polymeriser.TANK_DNA
            );
        }

        return super.canProgress();
    }

    @Override
    protected void onFinishTask() {
        super.onFinishTask();

        final ItemStack serumStack =
                this.getUtil().getStack(Polymeriser.SLOT_SERUM);

        Preconditions.checkState(!serumStack.isEmpty());

        this.getUtil().damageItem(
                serumStack,
                Polymeriser.SLOT_SERUM,
                -1
        );
    }
}
