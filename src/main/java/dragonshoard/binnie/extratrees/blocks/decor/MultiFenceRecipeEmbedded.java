
package dragonshoard.binnie.extratrees.blocks.decor;

import com.google.gson.JsonObject;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.binnie.extratrees.wood.WoodManager;
import dragonshoard.binnie.extratrees.wood.planks.IPlankType;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

public class MultiFenceRecipeEmbedded implements Recipe<Container> {

    public static final ResourceLocation ID =
            new ResourceLocation(
                    Constants.EXTRA_TREES_MOD_ID,
                    "multi_fence_embedded"
            );

    public static final RecipeType<MultiFenceRecipeEmbedded> TYPE =
            RecipeType.register(ID.toString());

    private final ResourceLocation id;

    public MultiFenceRecipeEmbedded() {
        this(ID);
    }

    public MultiFenceRecipeEmbedded(ResourceLocation id) {
        this.id = id;
    }

    private ItemStack getCraftingOutput(Container container) {
        if (container.getContainerSize() < 9) {
            return ItemStack.EMPTY;
        }

        for (int row = 0; row < 3; row++) {
            ItemStack first = container.getItem(row * 3);
            ItemStack middle = container.getItem(row * 3 + 1);
            ItemStack last = container.getItem(row * 3 + 2);

            if (first.isEmpty() || middle.isEmpty() || last.isEmpty()) {
                continue;
            }

            FenceType firstType = WoodManager.getFenceType(first);
            FenceType lastType = WoodManager.getFenceType(last);

            if (firstType == null
                    || !firstType.equals(lastType)
                    || firstType.isEmbossed()) {
                continue;
            }

            FenceDescription description =
                    WoodManager.getFenceDescription(first);

            if (description == null) {
                continue;
            }

            IPlankType primaryPlank = description.getPlankType();
            IPlankType middlePlank = WoodManager.getPlankType(middle);

            if (primaryPlank != middlePlank) {
                continue;
            }

            FenceType embossedType = new FenceType(
                    firstType.getSize(),
                    firstType.isSolid(),
                    true
            );

            return WoodManager.getFence(
                    primaryPlank,
                    description.getSecondaryPlankType(),
                    embossedType,
                    2
            );
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(Container container, Level level) {
        return !getCraftingOutput(container).isEmpty();
    }

    @Override
    public ItemStack assemble(
            Container container,
            RegistryAccess registryAccess
    ) {
        return getCraftingOutput(container).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        // The actual output depends on the items in the crafting grid.
        return new ItemStack(Items.OAK_FENCE);
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.create();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(Container container) {
        NonNullList<ItemStack> remaining =
                NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);

        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);

            if (!stack.isEmpty()) {
                remaining.set(
                        slot,
                        stack.getItem().getCraftingRemainingItem(stack)
                );
            }
        }

        return remaining;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public static class Serializer
            implements RecipeSerializer<MultiFenceRecipeEmbedded> {

        public static final Serializer INSTANCE = new Serializer();

        private Serializer() {
        }

        @Override
        public MultiFenceRecipeEmbedded fromJson(
                ResourceLocation id,
                JsonObject json
        ) {
            return new MultiFenceRecipeEmbedded(id);
        }

        @Override
        public MultiFenceRecipeEmbedded fromNetwork(
                ResourceLocation id,
                FriendlyByteBuf buffer
        ) {
            return new MultiFenceRecipeEmbedded(id);
        }

        @Override
        public void toNetwork(
                FriendlyByteBuf buffer,
                MultiFenceRecipeEmbedded recipe
        ) {
            // This recipe has no per-recipe data to synchronize.
        }
    }
}
