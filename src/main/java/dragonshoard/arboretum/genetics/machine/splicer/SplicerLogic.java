
package dragonshoard.arboretum.genetics.machine.splicer;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.core.genetics.IGene;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.errors.ErrorState;
import dragonshoard.arboretum.core.machines.power.ComponentProcess;
import dragonshoard.arboretum.core.machines.power.IProcess;
import dragonshoard.arboretum.genetics.config.ConfigurationMain;
import dragonshoard.arboretum.genetics.genetics.Engineering;
import dragonshoard.arboretum.genetics.machine.GeneticsErrorCode;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class SplicerLogic extends ComponentProcess implements IProcess {

	public static final int PROCESS_ENERGY = ConfigurationMain.splicerEnergy.get();
	public static final int PROCESS_LENGTH = ConfigurationMain.splicerTime.get();

    private int nOfGenes;

    public SplicerLogic(final Machine machine) {
        super(machine);
        this.nOfGenes = 0;
    }

    public static int getProcessLength(final int numberOfGenes) {
        float n = numberOfGenes;

        if (n > 1.0F) {
            n = 1.0F + (n - 1.0F) * 0.5F;
        }

        // Fix for division by zero.
        final int temp = (int) (PROCESS_LENGTH * n);

        return temp != 0 ? temp : 1;
    }

    public static int getProcessEnergy(final int numberOfGenes) {
        float n = numberOfGenes;

        if (n > 1.0F) {
            n = 1.0F + (n - 1.0F) * 0.5F;
        }

        return (int) (PROCESS_ENERGY * n);
    }

    public static int getGenesToUse(
            final ItemStack serum,
            final ItemStack target
    ) {
        if (serum.isEmpty() || target.isEmpty()) {
            return 1;
        }

        final IIndividual individual =
                AlleleManager.alleleRegistry.getIndividual(target);

        if (individual == null) {
            return 1;
        }

        final IGene[] genes = Engineering.getGenes(serum);

        if (genes.length == 0) {
            return 1;
        }

        final ISpeciesRoot speciesRoot = genes[0].getSpeciesRoot();

        if (individual.getGenome().getSpeciesRoot() != speciesRoot) {
            return 1;
        }

        int count = 0;

        for (final IGene gene : genes) {
            if (individual.getGenome().getActiveAllele(gene.getChromosome())
                            != gene.getAllele()
                    || individual.getGenome().getInactiveAllele(gene.getChromosome())
                            != gene.getAllele()) {
                ++count;
            }
        }

        return Math.max(count, 1);
    }

    @Override
    public int getProcessLength() {
        return getProcessLength(this.getNumberOfGenes());
    }

    @Override
    public int getProcessEnergy() {
        return getProcessEnergy(this.getNumberOfGenes());
    }

    @Override
    public void onInventoryUpdate() {
        super.onInventoryUpdate();

        final ItemStack serum =
                this.getUtil().getStack(Splicer.SLOT_SERUM_VIAL);

        final ItemStack target =
                this.getUtil().getStack(Splicer.SLOT_TARGET);

        this.nOfGenes = getGenesToUse(serum, target);
    }

    private int getFullNumberOfGenes() {
        final ItemStack serum =
                this.getUtil().getStack(Splicer.SLOT_SERUM_VIAL);

        if (serum.isEmpty()) {
            return 1;
        }

        return Engineering.getGenes(serum).length;
    }

    private int getNumberOfGenes() {
        return this.nOfGenes;
    }

    @Override
    public String getTooltip() {
        final int n = this.getNumberOfGenes();
        final int f = this.getFullNumberOfGenes();

        return "Splicing in " + n
                + ((f > 1) ? ("/" + f) : "")
                + " gene" + ((n > 1) ? "s" : "");
    }

    @Override
    public ErrorState canWork() {
        if (this.getUtil().isSlotEmpty(Splicer.SLOT_TARGET)) {
            return new ErrorState(
                    GeneticsErrorCode.NO_INDIVIDUAL,
                    Splicer.SLOT_TARGET
            );
        }

        final ItemStack serum =
                this.getUtil().getStack(Splicer.SLOT_SERUM_VIAL);

        if (serum.isEmpty()) {
            return new ErrorState(
                    GeneticsErrorCode.NO_SERUM,
                    Splicer.SLOT_SERUM_VIAL
            );
        }

        final ErrorState state = this.isValidSerum();

        if (state != null) {
            return state;
        }

        if (Engineering.getCharges(serum) == 0) {
            return new ErrorState(GeneticsErrorCode.EMPTY_SERUM);
        }

        return super.canWork();
    }

    @Nullable
    public ErrorState isValidSerum() {
        final ItemStack serum =
                this.getUtil().getStack(Splicer.SLOT_SERUM_VIAL);

        if (serum.isEmpty()) {
            return null;
        }

        final ItemStack target =
                this.getUtil().getStack(Splicer.SLOT_TARGET);

        final IGene[] genes = Engineering.getGenes(serum);

        if (genes.length == 0) {
            return new ErrorState(GeneticsErrorCode.INVALID_SERUM_NO);
        }

        final ISpeciesRoot speciesRoot = genes[0].getSpeciesRoot();

        if (!speciesRoot.isMember(target)) {
            return new ErrorState(
                    GeneticsErrorCode.INVALID_SERUM_MISMATCH
            );
        }

        final IIndividual individual = speciesRoot.getMember(target);

        if (individual == null) {
            return new ErrorState(
                    GeneticsErrorCode.INVALID_SERUM_MISMATCH
            );
        }

        boolean hasAll = true;

        for (final IGene gene : genes) {
            if (hasAll) {
                final IAllele activeAllele =
                        individual.getGenome().getActiveAllele(
                                gene.getChromosome()
                        );

                final IAllele inactiveAllele =
                        individual.getGenome().getInactiveAllele(
                                gene.getChromosome()
                        );

                hasAll = activeAllele.getUID().equals(gene.getAllele().getUID())
                        && inactiveAllele.getUID().equals(gene.getAllele().getUID());
            }
        }

        if (hasAll) {
            return new ErrorState(GeneticsErrorCode.DEFUNCT_SERUM);
        }

        return null;
    }

    @Override
    protected void onFinishTask() {
        super.onFinishTask();

        final ItemStack serum =
                this.getUtil().getStack(Splicer.SLOT_SERUM_VIAL);

        Preconditions.checkState(!serum.isEmpty());

        final ItemStack target =
                this.getUtil().getStack(Splicer.SLOT_TARGET);

        Preconditions.checkState(!target.isEmpty());

        final IGene[] genes = Engineering.getGenes(serum);

        for (final IGene gene : genes) {
            Splicer.setGene(gene, target, true, true);
        }

        this.getUtil().damageItem(
                serum,
                Splicer.SLOT_SERUM_VIAL,
                1
        );
    }
}
