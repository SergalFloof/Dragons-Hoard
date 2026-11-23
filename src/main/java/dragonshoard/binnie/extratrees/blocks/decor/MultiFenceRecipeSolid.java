
package dragonshoard.binnie.extratrees.blocks.decor;

import com.google.gson.JsonObject;

import dragonshoard.binnie.extratrees.wood.WoodManager;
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

import java.util.List;

public class MultiFenceRecipeSolid implements Recipe<Container> {

    public static final ResourceLocation ID =
            new ResourceLocation(
                    Constants.EXTRA_TREES_MOD_ID,
                    "multi_fence_solid"
            );

    public static final Serializer SERIALIZER = new Serializer();

    private ItemStack createResult(Container container) {
        if (container.getContainerSize() != 9) {
            return ItemStack.EMPTY;
        }

        for (int row = 0; row < 3; row++) {
            ItemStack first = container.getItem(row * 3);
            ItemStack second = container.getItem(row * 3 + 1);
            ItemStack third = container.getItem(row * 3 + 2);

            if (first.isEmpty() || second.isEmpty() || third.isEmpty()) {
                continue;
            }

            FenceType type = WoodManager.getFenceType(first);
            FenceType secondType = WoodManager.getFenceType(second);
            FenceType thirdType = WoodManager.getFenceType(third);

            if (type == null
                    || !type.equals(secondType)
                    || !type.equals(thirdType)
                    || type.isSolid()) {
                continue;
            }

            FenceDescription description =
                    WoodManager.getFenceDescription(first);

            if (description == null) {
                continue;
            }

            FenceType solidType = new FenceType(
                    type.getSize(),
                    true,
                    type.isEmbossed()
            );

            return WoodManager.getFence(
                    description.getPlankType(),
                    description.getSecondaryPlankType(),
                    solidType,
                    2
            );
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
            implements RecipeSerializer<MultiFenceRecipeSolid> {

        @Override
        public MultiFenceRecipeSolid fromJson(
                ResourceLocation id,
                JsonObject json
        ) {
            return new MultiFenceRecipeSolid();
        }

        @Override
        public MultiFenceRecipeSolid fromNetwork(
                ResourceLocation id,
                FriendlyByteBuf buffer
        ) {
            return new MultiFenceRecipeSolid();
        }

        @Override
        public void toNetwork(
                FriendlyByteBuf buffer,
                MultiFenceRecipeSolid recipe
        ) {
            // This recipe has no additional data to synchronize.
        }
    }
}
