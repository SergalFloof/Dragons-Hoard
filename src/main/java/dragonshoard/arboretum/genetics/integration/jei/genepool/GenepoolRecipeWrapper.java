
package dragonshoard.arboretum.genetics.integration.jei.genepool;

import dragonshoard.arboretum.core.fluids.Fluids;
import dragonshoard.arboretum.genetics.item.GeneticLiquid;
import dragonshoard.arboretum.genetics.item.GeneticsItems;
import dragonshoard.arboretum.genetics.machine.genepool.GenepoolLogic;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;

public class GenepoolRecipeWrapper {

    private static final ItemStack ENZYME = GeneticsItems.Enzyme.get(1);

    private final ItemStack input;
    private final FluidStack dnaOutput;
    private final FluidStack ethanolInput;

    public GenepoolRecipeWrapper(ItemStack input) {
        this.input = input.copy();

        int dnaAmount = GenepoolLogic.getDNAAmount(input);

        this.dnaOutput = GeneticLiquid.RawDNA.get(dnaAmount);
        this.ethanolInput = Fluids.BIO_ETHANOL.getFluid(
                Math.round(dnaAmount * 1.2F)
        );
    }

    public ItemStack getEnzyme() {
        return ENZYME.copy();
    }

    public ItemStack getInput() {
        return input;
    }

    public FluidStack getDnaOutput() {
        return dnaOutput;
    }

    public FluidStack getEthanolInput() {
        return ethanolInput;
    }

    public float getUsedEnzyme() {
        return GenepoolLogic.ENZYME_PER_PROCESS;
    }
}
