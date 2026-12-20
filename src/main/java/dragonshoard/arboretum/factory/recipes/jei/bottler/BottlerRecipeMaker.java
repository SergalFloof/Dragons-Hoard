
package dragonshoard.arboretum.factory.recipes.jei.bottler;

import java.util.ArrayList;
import java.util.List;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IIngredientManager;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.registries.ForgeRegistries;

public final class BottlerRecipeMaker {

    private BottlerRecipeMaker() {
    }

    public static List<BottlerRecipeWrapper> getBottlerRecipes(
            IIngredientManager ingredientManager) {

        List<BottlerRecipeWrapper> recipes = new ArrayList<>();

        for (ItemStack stack : ingredientManager.getAllIngredients(VanillaTypes.ITEM_STACK)) {

            if (stack.isEmpty()) {
                continue;
            }

            IFluidHandlerItem handler =
                    FluidUtil.getFluidHandler(stack.copy()).orElse(null);

            if (handler == null) {
                continue;
            }

            // Generate draining recipes.
            if (canDrain(handler)) {

                FluidStack drained = handler.drain(
                        Integer.MAX_VALUE,
                        FluidAction.SIMULATE
                );

                if (!drained.isEmpty()) {

                    FluidStack actualDrain = handler.drain(
                            drained.getAmount(),
                            FluidAction.EXECUTE
                    );

                    ItemStack drainedContainer = handler.getContainer();

                    if (!actualDrain.isEmpty() && !drainedContainer.isEmpty()) {
                        recipes.add(new BottlerRecipeWrapper(
                                stack,
                                actualDrain,
                                drainedContainer,
                                false
                        ));
                    }
                }
            }

            // Generate filling recipes.
            for (var fluid : ForgeRegistries.FLUIDS.getValues()) {

                IFluidHandlerItem simulatedHandler =
                        FluidUtil.getFluidHandler(stack.copy()).orElse(null);

                if (simulatedHandler == null) {
                    continue;
                }

                int simulatedAmount = simulatedHandler.fill(
                        new FluidStack(fluid, Integer.MAX_VALUE),
                        FluidAction.SIMULATE
                );

                if (simulatedAmount <= 0) {
                    continue;
                }

                IFluidHandlerItem fillingHandler =
                        FluidUtil.getFluidHandler(stack.copy()).orElse(null);

                if (fillingHandler == null) {
                    continue;
                }

                int filledAmount = fillingHandler.fill(
                        new FluidStack(fluid, simulatedAmount),
                        FluidAction.EXECUTE
                );

                ItemStack filledContainer = fillingHandler.getContainer();

                if (filledAmount > 0 && !filledContainer.isEmpty()) {
                    recipes.add(new BottlerRecipeWrapper(
                            stack,
                            new FluidStack(fluid, filledAmount),
                            filledContainer,
                            true
                    ));
                }
            }
        }

        return recipes;
    }

    private static boolean canDrain(IFluidHandler handler) {

        for (int tank = 0; tank < handler.getTanks(); tank++) {

            if (!handler.getFluidInTank(tank).isEmpty()) {
                return true;
            }
        }

        return false;
    }
}
