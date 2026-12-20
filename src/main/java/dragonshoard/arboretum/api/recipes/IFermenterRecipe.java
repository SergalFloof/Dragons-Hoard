package dragonshoard.arboretum.api.recipes;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

/**
 * Represents a fermenter recipe.
 */
public interface IFermenterRecipe extends IForestryRecipe, Comparable<IFermenterRecipe> {

    /**
     * @return Item stack representing the input resource.
     */
    ItemStack getResource();

    /**
     * @return Legacy ore dictionary name for the input resource.
     *         Migrate this to item tags where possible.
     */
    @Deprecated
    @Nullable
    String getResourceOreName();

    /**
     * @return Fluid stack representing the input fluid resource.
     */
    FluidStack getFluidResource();

    /**
     * @return Amount of the resource that must be fermented for output to be
     *         deposited into the product tank.
     */
    int getFermentationValue();

    /**
     * @return Modifier for the amount of liquid output per work cycle
     *         (water = 1.0f, honey = 1.5f).
     */
    float getModifier();

    /**
     * @return Fluid representing the output. The amount is determined by
     *         fermentation value multiplied by the modifier.
     */
    Fluid getOutput();
}