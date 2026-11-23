
package dragonshoard.binnie.extratrees.integration.jei.multifence;

import dragonshoard.binnie.extratrees.blocks.decor.MultiFenceRecipePattern;
import dragonshoard.binnie.extratrees.wood.WoodManager;
import dragonshoard.binnie.extratrees.wood.planks.IPlankType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.world.item.ItemStack;

public class MultiFenceRecipeSizeWrapper {

    @Nullable
    private final IPlankType plankType;

    @Nullable
    private final IPlankType plankTypeSecond;

    private final MultiFenceRecipePattern pattern;
    private final String[] recipePattern;

    private final List<List<ItemStack>> inputs;
    private final List<ItemStack> outputs;

    public MultiFenceRecipeSizeWrapper(MultiFenceRecipePattern pattern) {
        this(pattern, null, null);
    }

    public MultiFenceRecipeSizeWrapper(
            MultiFenceRecipePattern pattern,
            @Nullable IPlankType plankType
    ) {
        this(pattern, plankType, null);
    }

    public MultiFenceRecipeSizeWrapper(
            MultiFenceRecipePattern pattern,
            @Nullable IPlankType plankType,
            @Nullable IPlankType plankTypeSecond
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
            types.add(Collections.singletonList(plankType.getStack(false)));
        } else {
            List<ItemStack> planks =
                    new ArrayList<>(WoodManager.getAllPlankStacks().values());

            Collections.shuffle(planks);
            types.add(planks);
        }

        if (typeCount > 1) {
            if (plankTypeSecond != null) {
                types.add(Collections.singletonList(
                        plankTypeSecond.getStack(false)
                ));
            } else {
                List<ItemStack> planks;

                if (plankType != null) {
                    planks = new ArrayList<>(
                            WoodManager.getAllPlankStacks(plankType)
                    );
                } else {
                    planks = new ArrayList<>(
                            WoodManager.getAllPlankStacks().values()
                    );
                }

                Collections.shuffle(planks);
                types.add(planks);
            }
        } else {
            types.add(types.get(0));
        }

        // Build the nine crafting-grid ingredient positions.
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

        // Generate the possible fence outputs.
        int size = typeCount > 1 || plankType == null
                ? types.get(1).size()
                : 1;

        for (int i = 0; i < size; i++) {
            IPlankType primary = plankType;

            if (primary == null) {
                primary = WoodManager.getPlankType(types.get(0).get(i));
            }

            IPlankType secondary = plankTypeSecond;

            if (secondary == null) {
                secondary = WoodManager.getPlankType(types.get(1).get(i));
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
    public IPlankType getPlankType() {
        return plankType;
    }

    @Nullable
    public IPlankType getPlankTypeSecond() {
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
