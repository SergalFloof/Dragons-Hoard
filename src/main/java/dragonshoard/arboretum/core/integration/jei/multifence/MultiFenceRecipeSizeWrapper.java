
package dragonshoard.arboretum.core.integration.jei.multifence;

import javax.annotation.Nullable;

import dragonshoard.arboretum.decor.multifence.MultiFenceManager;
import dragonshoard.arboretum.decor.multifence.MultiFenceRecipePattern;
import dragonshoard.arboretum.design.carpentry.CarpentryWoodMaterial;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.world.item.ItemStack;

public class MultiFenceRecipeSizeWrapper implements IMultiFenceRecipeWrapper {

    @Nullable
    private final CarpentryWoodMaterial plankType;

    @Nullable
    private final CarpentryWoodMaterial plankTypeSecond;

    private final MultiFenceRecipePattern pattern;
    private final String[] recipePattern;

    private final List<List<ItemStack>> inputs;
    private final List<ItemStack> outputs;

    public MultiFenceRecipeSizeWrapper(MultiFenceRecipePattern pattern) {
        this(pattern, null, null);
    }

    public MultiFenceRecipeSizeWrapper(
            MultiFenceRecipePattern pattern,
            @Nullable CarpentryWoodMaterial plankType
    ) {
        this(pattern, plankType, null);
    }

    public MultiFenceRecipeSizeWrapper(
            MultiFenceRecipePattern pattern,
            @Nullable CarpentryWoodMaterial plankType,
            @Nullable CarpentryWoodMaterial plankTypeSecond
    ) {
        this.pattern = pattern;
        this.plankType = plankType;
        this.plankTypeSecond = plankTypeSecond;

        String recipe = pattern.getPattern();

        this.recipePattern = new String[]{
                recipe.substring(0, 3),
                recipe.substring(3, 6),
                recipe.substring(6, 9)
        };

        this.inputs = new ArrayList<>();
        this.outputs = new ArrayList<>();

        createIngredients();
    }

    private void createIngredients() {
        int typeCount = pattern.getTypeCount();

        List<List<ItemStack>> types = new ArrayList<>();

        if (plankType != null) {
            types.add(Collections.singletonList(
                    plankType.getStack(false)
            ));
        } else {
            List<ItemStack> planks = new ArrayList<>();

            for (CarpentryWoodMaterial material :
                    CarpentryWoodMaterial.values()) {
                ItemStack stack = material.getStack(false);

                if (!stack.isEmpty()) {
                    planks.add(stack);
                }
            }

            Collections.shuffle(planks);
            types.add(planks);
        }

        if (typeCount > 1) {
            if (plankTypeSecond != null) {
                types.add(Collections.singletonList(
                        plankTypeSecond.getStack(false)
                ));
            } else {
                List<ItemStack> planks = new ArrayList<>();

                if (plankType != null) {
                    for (CarpentryWoodMaterial material :
                            CarpentryWoodMaterial.values()) {
                        ItemStack stack = material.getStack(false);

                        if (!stack.isEmpty()
                                && material != plankType) {
                            planks.add(stack);
                        }
                    }
                } else {
                    planks.addAll(types.get(0));
                }

                Collections.shuffle(planks);
                types.add(planks);
            }
        } else {
            types.add(types.get(0));
        }

        for (int row = 0; row < 3; row++) {
            String rowPattern = recipePattern[row];

            for (int column = 0; column < 3; column++) {
                char ingredient = rowPattern.charAt(column);

                if (ingredient == '0') {
                    inputs.add(types.get(0));
                } else if (ingredient == '1') {
                    inputs.add(types.get(1));
                } else {
                    inputs.add(Collections.singletonList(ItemStack.EMPTY));
                }
            }
        }

        int size = typeCount > 1 || plankType == null
                ? types.get(1).size()
                : 1;

        for (int i = 0; i < size; i++) {
            CarpentryWoodMaterial primary = plankType;

            if (primary == null) {
                primary = MultiFenceManager.getPlankMaterial(
                        types.get(0).get(i)
                );
            }

            CarpentryWoodMaterial secondary = plankTypeSecond;

            if (secondary == null) {
                secondary = MultiFenceManager.getPlankMaterial(
                        types.get(1).get(i)
                );
            }

            if (primary != null && secondary != null) {
                outputs.add(pattern.createFence(primary, secondary));
            }
        }
    }

    public MultiFenceRecipePattern getPattern() {
        return pattern;
    }

    @Nullable
    public CarpentryWoodMaterial getPlankType() {
        return plankType;
    }

    @Nullable
    public CarpentryWoodMaterial getPlankTypeSecond() {
        return plankTypeSecond;
    }

    public List<List<ItemStack>> getInputs() {
        return inputs;
    }

    public List<ItemStack> getOutputs() {
        return outputs;
    }

    public int getWidth() {
        return 3;
    }

    public int getHeight() {
        return 3;
    }
}
