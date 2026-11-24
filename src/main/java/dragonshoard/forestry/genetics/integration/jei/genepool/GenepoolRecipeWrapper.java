
package dragonshoard.forestry.genetics.integration.jei.genepool;

import dragonshoard.forestry.core.fluids.Fluids;
import dragonshoard.forestry.genetics.item.GeneticLiquid;
import dragonshoard.forestry.genetics.item.GeneticsItems;
import dragonshoard.forestry.genetics.machine.genepool.GenepoolLogic;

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
