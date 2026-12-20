
package dragonshoard.arboretum.genetics.integration.jei.sequencer;

import net.minecraft.world.item.ItemStack;

public class SequencerRecipeWrapper {
    private final ItemStack input;

    public SequencerRecipeWrapper(ItemStack input) {
        this.input = input.copy();
    }

    public ItemStack getInput() {
        return input.copy();
    }
}
