
package dragonshoard.binnie.extratrees.integration.jei.fruitpress;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public class FruitPressRecipeWrapper {

    private final ItemStack input;
    private final FluidStack output;

    public FruitPressRecipeWrapper(ItemStack input, FluidStack output) {
        this.input = input;
        this.output = output;
    }

    public ItemStack getInput() {
        return input;
    }

    public FluidStack getOutput() {
        return output;
    }
}
