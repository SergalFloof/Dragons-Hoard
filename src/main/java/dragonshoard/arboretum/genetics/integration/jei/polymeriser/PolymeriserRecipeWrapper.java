
package dragonshoard.arboretum.genetics.integration.jei.polymeriser;

import dragonshoard.arboretum.genetics.item.GeneticLiquid;
import dragonshoard.arboretum.genetics.machine.polymeriser.PolymeriserLogic;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public class PolymeriserRecipeWrapper {

    private final ItemStack input;
    private final ItemStack output;
    private final FluidStack dna;
    private final FluidStack bacteria;

    public PolymeriserRecipeWrapper(ItemStack input) {
        this.input = input.copy();

        int processCount = input.getDamageValue();

        int dnaAmount = (int) (
                PolymeriserLogic.getDNAPerProcess(input) * processCount
        );

        int bacteriaAmount = (int) (
                PolymeriserLogic.getBacteriaPerProcess(input) * processCount
        );

        this.dna = GeneticLiquid.RawDNA.get(dnaAmount);
        this.bacteria = GeneticLiquid.BacteriaPoly.get(bacteriaAmount);

        this.output = input.copy();
        this.output.setDamageValue(0);
    }

    public ItemStack getInput() {
        return input.copy();
    }

    public ItemStack getOutput() {
        return output.copy();
    }

    public FluidStack getDNA() {
        return dna.copy();
    }

    public FluidStack getBacteria() {
        return bacteria.copy();
    }
}
