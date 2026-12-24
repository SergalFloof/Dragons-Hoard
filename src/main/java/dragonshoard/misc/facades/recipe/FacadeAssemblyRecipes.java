
package dragonshoard.misc.facades.recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableSet;

import dragonshoard.api.BCItems;
import dragonshoard.api.mj.MjAPI;
import dragonshoard.api.recipes.AssemblyRecipe;
import dragonshoard.api.recipes.IngredientStack;
import dragonshoard.core.recipe.ChangingItemStack;
import dragonshoard.core.recipe.ChangingObject;
import dragonshoard.core.util.ItemStackKey;
import dragonshoard.core.util.StackUtil;
import dragonshoard.misc.facades.item.ItemPluggableFacade;
import dragonshoard.misc.facades.plug.FacadeBlockStateInfo;
import dragonshoard.misc.facades.plug.FacadeInstance;
import dragonshoard.misc.facades.plug.FacadePhasedState;
import dragonshoard.misc.facades.plug.FacadeStateManager;
import dragonshoard.misc.facades.BCSiliconItems;

import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public class FacadeAssemblyRecipes extends AssemblyRecipe {

    public static final FacadeAssemblyRecipes INSTANCE = new FacadeAssemblyRecipes();

    private static final int TIME_GAP = 500;
    private static final long MJ_COST = 64L * MjAPI.MJ;

    private static final ChangingObject<Long> MJ_COSTS =
        new ChangingObject<>(new Long[] { MJ_COST });

    static {
        INSTANCE.setRegistryName(
            new ResourceLocation("dragons_hoard", "facade_recipes")
        );
    }

    public static ItemStack createFacadeStack(
        FacadeBlockStateInfo info,
        boolean isHollow
    ) {
        ItemStack stack = BCSiliconItems.plugFacade.createItemStack(
            FacadeInstance.createSingle(info, isHollow)
        );
        stack.setCount(6);
        return stack;
    }

    public ChangingItemStack[] getRecipeInputs() {
        ChangingItemStack[] inputs = new ChangingItemStack[2];

        inputs[0] = new ChangingItemStack(baseRequirementStack());

        NonNullList<ItemStack> list = NonNullList.create();

        for (FacadeBlockStateInfo info : FacadeStateManager.validFacadeStates.values()) {
            if (info.isVisible) {
                list.add(info.requiredStack);
                list.add(info.requiredStack);
            }
        }

        inputs[1] = new ChangingItemStack(list);
        inputs[1].setTimeGap(TIME_GAP);

        return inputs;
    }

    public ChangingItemStack getRecipeOutputs() {
        NonNullList<ItemStack> list = NonNullList.create();

        for (FacadeBlockStateInfo info : FacadeStateManager.validFacadeStates.values()) {
            if (info.isVisible) {
                list.add(createFacadeStack(info, false));
                list.add(createFacadeStack(info, true));
            }
        }

        ChangingItemStack changing = new ChangingItemStack(list);
        changing.setTimeGap(TIME_GAP);

        return changing;
    }

    public ChangingObject<Long> getMjCost() {
        return MJ_COSTS;
    }

    @Override
    public Set<ItemStack> getOutputs(NonNullList<ItemStack> inputs) {
        if (!StackUtil.contains(baseRequirementStack(), inputs)) {
            return Collections.emptySet();
        }

        List<ItemStack> stacks = new ArrayList<>();

        for (ItemStack input : inputs) {
            if (input.isEmpty()) {
                continue;
            }

            ItemStack stack = input.copy();
            stack.setCount(1);

            List<FacadeBlockStateInfo> infos =
                FacadeStateManager.stackFacades.get(new ItemStackKey(stack));

            if (infos == null || infos.isEmpty()) {
                continue;
            }

            for (FacadeBlockStateInfo info : infos) {
                stacks.add(createFacadeStack(info, false));
                stacks.add(createFacadeStack(info, true));
            }
        }

        return ImmutableSet.copyOf(stacks);
    }

    private static ItemStack baseRequirementStack() {
        if (BCItems.Transport.PIPE_STRUCTURE == null) {
            return new ItemStack(Items.BRICK);
        }

        return new ItemStack(BCItems.Transport.PIPE_STRUCTURE, 3);
    }

    @Override
    public Set<ItemStack> getOutputPreviews() {
        return Collections.emptySet();
    }

    @Override
    public Set<IngredientStack> getInputsFor(@Nonnull ItemStack output) {
        FacadePhasedState state =
            ItemPluggableFacade.getStates(output).getCurrentStateForStack();

        ItemStack stateRequirement = state.stateInfo.requiredStack;

        IngredientStack ingredientType =
            new IngredientStack(Ingredient.of(stateRequirement));

        IngredientStack ingredientBase =
            new IngredientStack(Ingredient.of(baseRequirementStack()), 3);

        return ImmutableSet.of(ingredientType, ingredientBase);
    }

    @Override
    public long getRequiredMicroJoulesFor(@Nonnull ItemStack output) {
        return MJ_COST;
    }
}
