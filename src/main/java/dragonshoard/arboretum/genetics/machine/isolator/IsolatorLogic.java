
package dragonshoard.arboretum.genetics.machine.isolator;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.genetics.Gene;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.MachineUtil;
import dragonshoard.arboretum.core.machines.errors.ErrorState;
import dragonshoard.arboretum.core.machines.inventory.IChargedSlots;
import dragonshoard.arboretum.core.machines.power.ComponentProcessSetCost;
import dragonshoard.arboretum.core.machines.power.IProcess;
import dragonshoard.arboretum.genetics.config.ConfigurationMain;
import dragonshoard.arboretum.genetics.item.ItemSequence;
import dragonshoard.arboretum.genetics.machine.GeneticsErrorCode;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

public class IsolatorLogic extends ComponentProcessSetCost
        implements IProcess {

    public static final float ENZYME_PER_PROCESS = 0.5f;
    public static final int ETHANOL_PER_PROCESS = 10;
    public static final float TARGET_LOSS_CHANCE = 0.05f;

    public IsolatorLogic(final Machine machine) {
        super(
                machine,
                ConfigurationMain.isolatorEnergy.get(),
                ConfigurationMain.isolatorTime.get()
        );
    }

    @Override
    public ErrorState canWork() {
        if (this.getUtil().isSlotEmpty(Isolator.SLOT_TARGET)) {
            return new ErrorState(
                    GeneticsErrorCode.NO_INDIVIDUAL,
                    Isolator.SLOT_TARGET
            );
        }

        if (!this.getUtil().isSlotEmpty(Isolator.SLOT_RESULUT)) {
            return new ErrorState(
                    GeneticsErrorCode.ISOLATOR_NO_ROOM,
                    Isolator.SLOT_FINISHED
            );
        }

        if (this.getUtil().isSlotEmpty(Isolator.SLOT_SEQUENCER_VIAL)) {
            return new ErrorState(
                    GeneticsErrorCode.ISOLATOR_NO_EMPTY_SEQUENCER,
                    Isolator.SLOT_SEQUENCER_VIAL
            );
        }

        return super.canWork();
    }

    @Override
    public ErrorState canProgress() {
        if (!this.getUtil().liquidInTank(
                Isolator.TANK_ETHANOL,
                ETHANOL_PER_PROCESS
        )) {
            return new ErrorState(
                    GeneticsErrorCode.ISOLATOR_INSUFFICIENT_ETHANOL,
                    Isolator.TANK_ETHANOL
            );
        }

        if (this.getUtil().getSlotCharge(Isolator.SLOT_ENZYME) == 0.0f) {
            return new ErrorState(
                    GeneticsErrorCode.NO_ENZYME,
                    Isolator.SLOT_ENZYME
            );
        }

        return super.canProgress();
    }

    @Override
    protected void onFinishTask() {
        super.onFinishTask();

        final RandomSource random = this.getMachine().getWorld().random;
        final MachineUtil util = this.getUtil();

        final ItemStack target =
                util.getStack(Isolator.SLOT_TARGET);

        final ISpeciesRoot root =
                AlleleManager.alleleRegistry.getSpeciesRoot(target);

        if (root == null) {
            return;
        }

        final IIndividual individual = root.getMember(target);

        if (individual == null) {
            return;
        }

        final IChromosomeType[] karyotype = root.getKaryotype();

        if (karyotype.length == 0) {
            return;
        }

        final IChromosomeType chromosome =
                karyotype[random.nextInt(karyotype.length)];

        final IGenome genome = individual.getGenome();

        final IAllele allele = random.nextBoolean()
                ? genome.getActiveAllele(chromosome)
                : genome.getInactiveAllele(chromosome);

        final Gene gene = Gene.create(allele, chromosome, root);

        final ItemStack serum = ItemSequence.create(gene);

        util.setStack(Isolator.SLOT_RESULUT, serum);
        util.decreaseStack(Isolator.SLOT_SEQUENCER_VIAL, 1);

        if (random.nextFloat() < TARGET_LOSS_CHANCE) {
            util.decreaseStack(Isolator.SLOT_TARGET, 1);
        }

        util.drainTank(
                Isolator.TANK_ETHANOL,
                ETHANOL_PER_PROCESS
        );
    }

    @Override
    protected void onTickTask() {
        final IChargedSlots chargedSlots =
                this.getMachine().getInterface(IChargedSlots.class);

        chargedSlots.alterCharge(
                Isolator.SLOT_ENZYME,
                -ENZYME_PER_PROCESS * this.getProgressPerTick() / 100.0f
        );
    }
}
