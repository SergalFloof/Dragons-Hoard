
package dragonshoard.arboretum.genetics.integration.jei.isolator;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.fluids.Fluids;
import dragonshoard.arboretum.genetics.item.GeneticsItems;
import dragonshoard.arboretum.genetics.machine.isolator.IsolatorLogic;

public class IsolatorRecipeWrapper {

    private static final ItemStack EMPTY_SEQUENCE =
            GeneticsItems.EmptySequencer.get(1);

    private static final ItemStack ENZYME =
            GeneticsItems.Enzyme.get(1);

    private final ItemStack input;
    private final ItemStack output;

    public IsolatorRecipeWrapper(ItemStack input, ItemStack output) {
        this.input = input.copy();
        this.output = output.copy();
    }

    public ItemStack getInput() {
        return input.copy();
    }

    public ItemStack getOutput() {
        return output.copy();
    }

    public ItemStack getEmptySequencer() {
        return EMPTY_SEQUENCE.copy();
    }

    public ItemStack getEnzyme() {
        return ENZYME.copy();
    }

    @Nullable
    public FluidStack getEthanol() {
        return Fluids.BIO_ETHANOL.getFluid(
                IsolatorLogic.ETHANOL_PER_PROCESS
        );
    }

    public float getLossChance() {
        return IsolatorLogic.TARGET_LOSS_CHANCE;
    }
}
