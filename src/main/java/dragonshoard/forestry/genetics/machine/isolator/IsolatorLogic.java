package dragonshoard.forestry.genetics.machine.isolator;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.IGenome;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.genetics.Gene;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.MachineUtil;
import dragonshoard.forestry.core.machines.errors.ErrorState;
import dragonshoard.forestry.core.machines.inventory.IChargedSlots;
import dragonshoard.forestry.core.machines.power.ComponentProcessSetCost;
import dragonshoard.forestry.core.machines.power.IProcess;
import dragonshoard.forestry.genetics.config.ConfigurationMain;
import dragonshoard.forestry.genetics.item.ItemSequence;
import dragonshoard.forestry.genetics.machine.GeneticsErrorCode;
import net.minecraft.item.ItemStack;

import java.util.Random;

public class IsolatorLogic extends ComponentProcessSetCost implements IProcess {
	public static final float ENZYME_PER_PROCESS = 0.5f;
	public static final int ETHANOL_PER_PROCESS = 10;
	public static final float TARGET_LOSS_CHANCE = 0.05f;

	public IsolatorLogic(final Machine machine) {
		super(machine, ConfigurationMain.isolatorEnergy, ConfigurationMain.isolatorTime);
	}

	@Override
	public ErrorState canWork() {
		if (this.getUtil().isSlotEmpty(Isolator.SLOT_TARGET)) {
			return new ErrorState(GeneticsErrorCode.NO_INDIVIDUAL, Isolator.SLOT_TARGET);
		}
		if (!this.getUtil().isSlotEmpty(Isolator.SLOT_RESULUT)) {
			return new ErrorState(GeneticsErrorCode.ISOLATOR_NO_ROOM, Isolator.SLOT_FINISHED);
		}
		if (this.getUtil().isSlotEmpty(Isolator.SLOT_SEQUENCER_VIAL)) {
			return new ErrorState(GeneticsErrorCode.ISOLATOR_NO_EMPTY_SEQUENCER, Isolator.SLOT_SEQUENCER_VIAL);
		}
		return super.canWork();
	}

	@Override
	public ErrorState canProgress() {
		if (!this.getUtil().liquidInTank(Isolator.TANK_ETHANOL, ETHANOL_PER_PROCESS)) {
			return new ErrorState(GeneticsErrorCode.ISOLATOR_INSUFFICIENT_ETHANOL, Isolator.TANK_ETHANOL);
		}
		if (this.getUtil().getSlotCharge(Isolator.SLOT_ENZYME) == 0.0f) {
			return new ErrorState(GeneticsErrorCode.NO_ENZYME, Isolator.SLOT_ENZYME);
		}
		return super.canProgress();
	}

	@Override
	protected void onFinishTask() {
		super.onFinishTask();
		final Random rand = this.getMachine().getWorld().rand;
		MachineUtil util = this.getUtil();
		final ISpeciesRoot root = AlleleManager.alleleRegistry.getSpeciesRoot(util.getStack(Isolator.SLOT_TARGET));
		if (root == null) {
			return;
		}
		final IIndividual individual = root.getMember(util.getStack(Isolator.SLOT_TARGET));
		if (individual == null) {
			return;
		}

		IChromosomeType[] karyotype = root.getKaryotype();
		IChromosomeType chromosome = karyotype[rand.nextInt(karyotype.length)];
		IGenome genome = individual.getGenome();
		IAllele allele = rand.nextBoolean() ? genome.getActiveAllele(chromosome) : genome.getInactiveAllele(chromosome);
		Gene gene = Gene.create(allele, chromosome, root);

		final ItemStack serum = ItemSequence.create(gene);
		util.setStack(Isolator.SLOT_RESULUT, serum);
		util.decreaseStack(Isolator.SLOT_SEQUENCER_VIAL, 1);
		if (rand.nextFloat() < TARGET_LOSS_CHANCE) {
			util.decreaseStack(Isolator.SLOT_TARGET, 1);
		}
		util.drainTank(Isolator.TANK_ETHANOL, ETHANOL_PER_PROCESS);
	}

	@Override
	protected void onTickTask() {
		IChargedSlots chargedSlots = this.getMachine().getInterface(IChargedSlots.class);
		chargedSlots.alterCharge(Isolator.SLOT_ENZYME, -ENZYME_PER_PROCESS * this.getProgressPerTick() / 100.0f);
	}
}
