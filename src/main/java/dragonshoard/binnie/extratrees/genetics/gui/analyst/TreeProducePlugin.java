
package dragonshoard.binnie.extratrees.genetics.gui.analyst;

import dragonshoard.binnie.extratrees.machines.brewery.recipes.BreweryRecipeManager;
import dragonshoard.binnie.extratrees.machines.distillery.recipes.DistilleryRecipeManager;
import dragonshoard.binnie.extratrees.machines.fruitpress.recipes.FruitPressRecipeManager;
import dragonshoard.forestry.api.genetics.analyst.IProducePlugin;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public class TreeProducePlugin implements IProducePlugin {

    @Override
    public void getFluids(
            ItemStack inputStack,
            NonNullList<FluidStack> outputFluids
    ) {
        FluidStack output = FruitPressRecipeManager.getOutput(inputStack);

        if (output != null) {
            outputFluids.add(output);
        }
    }

    @Override
    public void getFluids(
            FluidStack inputFluid,
            NonNullList<FluidStack> outputFluids
    ) {
        BreweryRecipeManager.getOutput(inputFluid, outputFluids);

        for (int level = 0; level < 3; level++) {
            FluidStack output = DistilleryRecipeManager.getOutput(
                    inputFluid,
                    level
            );

            if (output != null) {
                outputFluids.add(output);
            }
        }
    }

    @Override
    public void getItems(
            ItemStack inputStack,
            NonNullList<ItemStack> outputItems
    ) {
    }
}
