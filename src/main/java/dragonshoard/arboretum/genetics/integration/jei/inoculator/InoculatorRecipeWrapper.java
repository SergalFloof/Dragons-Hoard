
package dragonshoard.arboretum.genetics.integration.jei.inoculator;

import dragonshoard.arboretum.genetics.item.GeneticLiquid;
import dragonshoard.arboretum.genetics.machine.inoculator.InoculatorLogic;
import dragonshoard.arboretum.genetics.machine.splicer.SplicerLogic;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public class InoculatorRecipeWrapper {

    private static final FluidStack BACTERIA_VECTOR =
            GeneticLiquid.BacteriaVector.get(InoculatorLogic.BACTERIA_PER_PROCESS);

    private final ItemStack inputSerum;
    private final ItemStack wildcardTarget;
    private final boolean splicer;

    public InoculatorRecipeWrapper(
            ItemStack inputSerum,
            ItemStack wildcardTarget
    ) {
        this(inputSerum, wildcardTarget, false);
    }

    protected InoculatorRecipeWrapper(
            ItemStack inputSerum,
            ItemStack wildcardTarget,
            boolean splicer
    ) {
        this.inputSerum = inputSerum.copy();
        this.wildcardTarget = wildcardTarget.copy();
        this.splicer = splicer;
    }

    public ItemStack getInputSerum() {
        return inputSerum.copy();
    }

    public ItemStack getWildcardTarget() {
        return wildcardTarget.copy();
    }

    public FluidStack getBacteriaVector() {
        return BACTERIA_VECTOR.copy();
    }

    public boolean isSplicer() {
        return splicer;
    }

    public int getPower() {
        if (splicer) {
            int numGenes = SplicerLogic.getGenesToUse(
                    inputSerum,
                    wildcardTarget
            );

            return SplicerLogic.getProcessEnergy(numGenes);
        }

        return InoculatorLogic.getProcessBaseEnergy(inputSerum);
    }

    public int getProcessTicks() {
        if (splicer) {
            int numGenes = SplicerLogic.getGenesToUse(
                    inputSerum,
                    wildcardTarget
            );

            return SplicerLogic.getProcessLength(numGenes);
        }

        return InoculatorLogic.getProcessLength(inputSerum);
    }
}
