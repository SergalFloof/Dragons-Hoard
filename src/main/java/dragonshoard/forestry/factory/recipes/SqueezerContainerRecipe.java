
package dragonshoard.forestry.factory.recipes;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

import dragonshoard.forestry.api.recipes.ISqueezerRecipe;
import dragonshoard.forestry.core.utils.ItemStackUtil;

public class SqueezerContainerRecipe implements ISqueezerContainerRecipe {

    private final ItemStack emptyContainer;
    private final int processingTime;
    private final ItemStack remnants;
    private final float remnantsChance;

    public SqueezerContainerRecipe(
            ItemStack emptyContainer,
            int processingTime,
            ItemStack remnants,
            float remnantsChance
    ) {
        Preconditions.checkNotNull(emptyContainer);
        Preconditions.checkArgument(!emptyContainer.isEmpty());
        Preconditions.checkNotNull(remnants);

        this.emptyContainer = emptyContainer;
        this.processingTime = processingTime;
        this.remnants = remnants;
        this.remnantsChance = remnantsChance;
    }

    @Override
    public ItemStack getEmptyContainer() {
        return emptyContainer;
    }

    @Override
    public int getProcessingTime() {
        return processingTime;
    }

    @Override
    public ItemStack getRemnants() {
        return remnants;
    }

    @Override
    public float getRemnantsChance() {
        return remnantsChance;
    }

    @Nullable
    @Override
    public ISqueezerRecipe getSqueezerRecipe(ItemStack filledContainer) {
        if (filledContainer.isEmpty()) {
            return null;
        }

        FluidStack fluidOutput =
                FluidUtil.getFluidContained(filledContainer).orElse(FluidStack.EMPTY);

        if (fluidOutput.isEmpty()) {
            return null;
        }

        ItemStack filledContainerCopy =
                ItemStackUtil.createCopyWithCount(filledContainer, 1);

        NonNullList<ItemStack> input = NonNullList.create();
        input.add(filledContainerCopy);

        return new SqueezerRecipe(
                processingTime,
                input,
                fluidOutput,
                remnants,
                remnantsChance
        );
    }
}
