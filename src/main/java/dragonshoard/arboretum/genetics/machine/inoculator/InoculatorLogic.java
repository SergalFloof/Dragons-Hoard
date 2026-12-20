
package dragonshoard.arboretum.genetics.machine.inoculator;

import dragonshoard.arboretum.api.core.genetics.IGene;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.IItemSerum;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.MachineUtil;
import dragonshoard.arboretum.core.machines.errors.ErrorState;
import dragonshoard.arboretum.core.machines.power.ComponentProcess;
import dragonshoard.arboretum.core.machines.power.IProcess;
import dragonshoard.arboretum.genetics.config.ConfigurationMain;
import dragonshoard.arboretum.genetics.genetics.Engineering;
import dragonshoard.arboretum.genetics.machine.GeneticsErrorCode;
import dragonshoard.arboretum.genetics.machine.splicer.Splicer;
import dragonshoard.core.util.Translator;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class InoculatorLogic extends ComponentProcess implements IProcess {

	public static final int PROCESS_BASE_LENGTH =
	        ConfigurationMain.inoculatorTime.get();

	public static final int PROCESS_BASE_ENERGY =
	        ConfigurationMain.inoculatorEnergy.get();

    public static final int BACTERIA_PER_PROCESS = 15;

    private float bacteriaDrain;

    public InoculatorLogic(final Machine machine) {
        super(machine);
        this.bacteriaDrain = 0.0F;
    }

    public static int getProcessLength(final ItemStack itemStack) {
        return PROCESS_BASE_LENGTH * getNumberOfGenes(itemStack);
    }

    public static int getProcessBaseEnergy(final ItemStack itemStack) {
        return PROCESS_BASE_ENERGY * getNumberOfGenes(itemStack);
    }

    private static int getNumberOfGenes(final ItemStack serum) {
        if (serum.isEmpty()) {
            return 1;
        }

        return Engineering.getGenes(serum).length;
    }

    public static ItemStack applySerum(
            final ItemStack target,
            final ItemStack serum
    ) {
        ItemStack applied = target.copy();

        if (serum.isEmpty()
                || !(serum.getItem() instanceof IItemSerum serumItem)) {
            return applied;
        }

        final IGene[] genes = serumItem.getGenes(serum);

        for (final IGene gene : genes) {
            Splicer.setGene(gene, applied, true, true);
        }

        return applied;
    }

    @Override
    public int getProcessLength() {
        ItemStack stack = this.getUtil().getStack(0);
        return getProcessLength(stack);
    }

    @Override
    public int getProcessEnergy() {
        ItemStack stack = this.getUtil().getStack(0);
        return getProcessBaseEnergy(stack);
    }

    @Override
    public String getTooltip() {
        ItemStack stack = this.getUtil().getStack(0);
        int numberOfGenes = getNumberOfGenes(stack);

        if (numberOfGenes > 1) {
            return Translator.translateToLocalFormatted(
                    "genetics.machine.inoculator.tooltips.logic.genes",
                    numberOfGenes
            );
        }

        return Translator.translateToLocal(
                "genetics.machine.inoculator.tooltips.logic.gene"
        );
    }

    @Override
    public ErrorState canWork() {
        if (this.getUtil().isSlotEmpty(Inoculator.SLOT_TARGET)) {
            return new ErrorState(
                    GeneticsErrorCode.NO_INDIVIDUAL,
                    Inoculator.SLOT_TARGET
            );
        }

        if (this.getUtil().isSlotEmpty(Inoculator.SLOT_SERUM_VIAL)) {
            return new ErrorState(
                    GeneticsErrorCode.NO_SERUM,
                    Inoculator.SLOT_SERUM_VIAL
            );
        }

        final ErrorState state = this.isValidSerum();

        if (state != null) {
            return state;
        }

        ItemStack serum =
                this.getUtil().getStack(Inoculator.SLOT_SERUM_VIAL);

        if (!serum.isEmpty() && Engineering.getCharges(serum) == 0) {
            return new ErrorState(
                    GeneticsErrorCode.EMPTY_SERUM,
                    Inoculator.SLOT_SERUM_VIAL
            );
        }

        if (this.getUtil().isTankEmpty(Inoculator.TANK_VEKTOR)) {
            return new ErrorState(
                    GeneticsErrorCode.INOCULATOR_INSUFFICIENT_VECTOR,
                    Inoculator.TANK_VEKTOR
            );
        }

        return super.canWork();
    }

    @Nullable
    public ErrorState isValidSerum() {
        final ItemStack serum =
                this.getUtil().getStack(Inoculator.SLOT_SERUM_VIAL);

        final ItemStack target =
                this.getUtil().getStack(Inoculator.SLOT_TARGET);

        final IGene[] genes = Engineering.getGenes(serum);

        if (genes.length == 0) {
            return new ErrorState(GeneticsErrorCode.INVALID_SERUM_NO);
        }

        if (!genes[0].getSpeciesRoot().isMember(target)) {
            return new ErrorState(
                    GeneticsErrorCode.INVALID_SERUM_MISMATCH
            );
        }

        final IIndividual individual =
                genes[0].getSpeciesRoot().getMember(target);

        if (individual != null) {
            final IGenome genome = individual.getGenome();

            for (final IGene gene : genes) {
                final IAllele active =
                        genome.getActiveAllele(gene.getChromosome());

                final IAllele inactive =
                        genome.getInactiveAllele(gene.getChromosome());

                if (!active.getUID().equals(gene.getAllele().getUID())
                        || !inactive.getUID().equals(gene.getAllele().getUID())) {
                    return null;
                }
            }
        }

        return new ErrorState(GeneticsErrorCode.DEFUNCT_SERUM);
    }

    @Override
    protected void onFinishTask() {
        super.onFinishTask();

        MachineUtil util = this.getUtil();

        final ItemStack serum =
                util.getStack(Inoculator.SLOT_SERUM_VIAL);

        final ItemStack target =
                util.getStack(Inoculator.SLOT_TARGET);

        ItemStack applied = applySerum(target, serum);

        util.setStack(Inoculator.SLOT_TARGET, applied);
        util.damageItem(
                serum,
                Inoculator.SLOT_SERUM_VIAL,
                1
        );
    }

    @Override
    protected void onTickTask() {
        this.bacteriaDrain +=
                BACTERIA_PER_PROCESS / (float) this.getProcessLength();

        if (this.bacteriaDrain >= 1.0F) {
            this.getUtil().drainTank(Inoculator.TANK_VEKTOR, 1);
            --this.bacteriaDrain;
        }
    }
}
