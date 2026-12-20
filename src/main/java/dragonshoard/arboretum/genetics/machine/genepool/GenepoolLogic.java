
package dragonshoard.arboretum.genetics.machine.genepool;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.MachineUtil;
import dragonshoard.arboretum.core.machines.errors.ErrorState;
import dragonshoard.arboretum.core.machines.errors.MachineErrorCode;
import dragonshoard.arboretum.core.machines.inventory.IChargedSlots;
import dragonshoard.arboretum.core.machines.power.ComponentProcessSetCost;
import dragonshoard.arboretum.core.machines.power.IProcess;
import dragonshoard.arboretum.genetics.config.ConfigurationMain;
import dragonshoard.arboretum.genetics.item.GeneticLiquid;
import dragonshoard.arboretum.genetics.machine.GeneticsErrorCode;
import net.minecraft.world.item.ItemStack;

public class GenepoolLogic extends ComponentProcessSetCost implements IProcess {

    public static final float ENZYME_PER_PROCESS = 0.25F;

    private float ethanolDrain;

    public GenepoolLogic(final Machine machine) {
        super(
                machine,
                ConfigurationMain.genepoolEnergy.get(),
                ConfigurationMain.genepoolTime.get()
        );
        this.ethanolDrain = 0.0F;
    }

    public static int getDNAAmount(final ItemStack stack) {
        final ISpeciesRoot root = AlleleManager.alleleRegistry.getSpeciesRoot(stack);

        if (root == BeeManager.beeRoot) {
            if (BeeManager.beeRoot.isDrone(stack)) {
                return 10;
            }

            if (BeeManager.beeRoot.isMated(stack)) {
                return 50;
            }

            return 30;
        }

        return 10;
    }

    @Override
    public ErrorState canWork() {
        if (this.getUtil().isSlotEmpty(Genepool.SLOT_BEE)) {
            return new ErrorState(
                    GeneticsErrorCode.NO_INDIVIDUAL,
                    Genepool.SLOT_BEE
            );
        }

        return super.canWork();
    }

    @Override
    public ErrorState canProgress() {
        MachineUtil util = this.getUtil();
        ItemStack individual = util.getStack(Genepool.SLOT_BEE);

        if (!util.spaceInTank(
                Genepool.TANK_DNA,
                getDNAAmount(individual)
        )) {
            return new ErrorState(
                    MachineErrorCode.NO_SPACE_TANK,
                    new int[]{Genepool.SLOT_BEE}
            );
        }

        if (!util.liquidInTank(Genepool.TANK_ETHANOL, 1)) {
            return new ErrorState(
                    GeneticsErrorCode.GENEPOOL_INSUFFICIENT_ETHANOL,
                    Genepool.TANK_ETHANOL
            );
        }

        if (util.getSlotCharge(Genepool.SLOT_ENZYME) == 0.0F) {
            return new ErrorState(
                    GeneticsErrorCode.GENEPOOL_INSUFFICIENT_ENZYME,
                    Genepool.SLOT_ENZYME
            );
        }

        return super.canProgress();
    }

    @Override
    protected void onFinishTask() {
        super.onFinishTask();

        MachineUtil util = this.getUtil();
        ItemStack individual = util.getStack(Genepool.SLOT_BEE);
        int amount = getDNAAmount(individual);

        util.fillTank(
                Genepool.TANK_DNA,
                GeneticLiquid.RawDNA.get(amount)
        );

        util.deleteStack(Genepool.SLOT_BEE);
    }

    @Override
    protected void onTickTask() {
        MachineUtil util = this.getUtil();
        ItemStack individual = util.getStack(Genepool.SLOT_BEE);

        this.ethanolDrain += getDNAAmount(individual)
                * 1.2F
                * this.getProgressPerTick()
                / 100.0F;

        if (this.ethanolDrain >= 1.0F) {
            util.drainTank(Genepool.TANK_ETHANOL, 1);
            --this.ethanolDrain;
        }

        IChargedSlots chargedSlots =
                this.getMachine().getInterface(IChargedSlots.class);

        chargedSlots.alterCharge(
                Genepool.SLOT_ENZYME,
                -ENZYME_PER_PROCESS * this.getProgressPerTick() / 100.0F
        );
    }
}
