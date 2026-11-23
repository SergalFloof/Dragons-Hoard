
package dragonshoard.binnie.extratrees.blocks.decor;

import com.google.gson.JsonObject;

import dragonshoard.binnie.extratrees.wood.WoodManager;
import dragonshoard.binnie.extratrees.wood.planks.IPlankType;
import dragonshoard.forestry.core.config.Constants;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class MultiFenceRecipeSize implements Recipe<Container> {

    public static final ResourceLocation ID =
            new ResourceLocation(
                    Constants.EXTRA_TREES_MOD_ID,
                    "multi_fence_size"
            );

    public static final Serializer SERIALIZER = new Serializer();

    private ItemStack createResult(Container container) {
        if (container.getContainerSize() != 9) {
            return ItemStack.EMPTY;
        }

        StringBuilder recipePattern = new StringBuilder();
        List<IPlankType> types = new ArrayList<>();

        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);

            if (stack.isEmpty()) {
                recipePattern.append(' ');
                continue;
            }

            IPlankType type = WoodManager.getPlankType(stack);

            if (type == null) {
                return ItemStack.EMPTY;
            }

            if (!types.contains(type)) {
                types.add(type);

                if (types.size() > 2) {
                    return ItemStack.EMPTY;
                }
            }

            recipePattern.append(types.indexOf(type));
        }

        if (types.isEmpty()) {
            return ItemStack.EMPTY;
        }

        for (MultiFenceRecipePattern pattern : MultiFenceRecipePattern.VALUES) {
            if (pattern.matches(recipePattern.toString())
                    && pattern.getTypeCount() <= types.size()) {

                return pattern.createFence(
                        types.get(0),
                        types.get(pattern.getTypeCount() - 1)
                );
            }
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(Container container, Level level) {
        return !createResult(container).isEmpty();
    }

    @Override
    public ItemStack assemble(
            Container container,
            RegistryAccess registryAccess
    ) {
        return createResult(container).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        // The actual output depends on the plank types in the crafting grid.
        return new ItemStack(Items.OAK_FENCE);
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.create();
    }

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeType.CRAFTING;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public static class Serializer
            implements RecipeSerializer<MultiFenceRecipeSize> {

        @Override
        public MultiFenceRecipeSize fromJson(
                ResourceLocation id,
                JsonObject json
        ) {
            return new MultiFenceRecipeSize();
        }

        @Override
        public MultiFenceRecipeSize fromNetwork(
                ResourceLocation id,
                FriendlyByteBuf buffer
        ) {
            return new MultiFenceRecipeSize();
        }

        @Override
        public void toNetwork(
                FriendlyByteBuf buffer,
                MultiFenceRecipeSize recipe
        ) {
            // This recipe has no additional data to synchronize.
        }
    }
}
