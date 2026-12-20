
package dragonshoard.arboretum.genetics.integration.jei.inoculator;

import net.minecraft.world.item.ItemStack;

public class SplicerRecipeWrapper extends InoculatorRecipeWrapper {

    public SplicerRecipeWrapper(ItemStack inputSerum, ItemStack wildcardTarget) {
        super(inputSerum, wildcardTarget, true);
    }
}
