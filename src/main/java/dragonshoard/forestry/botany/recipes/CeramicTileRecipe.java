
package dragonshoard.forestry.botany.recipes;



import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.forestry.botany.ceramic.brick.CeramicBrickType;
import dragonshoard.forestry.botany.items.ItemCeramicBrick;
import dragonshoard.forestry.botany.registration.BotanyBlockRegistration;
import dragonshoard.forestry.botany.registration.BotanyItemRegistration;
import dragonshoard.forestry.botany.registration.BotanyRecipeRegistration;

public class CeramicTileRecipe extends CustomRecipe {

    private ItemStack cached = ItemStack.EMPTY;

    public CeramicTileRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer inventory, Level level) {
        cached = getCraftingResult(inventory);
        return !cached.isEmpty();
    }

    private ItemStack getCraftingResult(CraftingContainer inventory) {
        List<ItemStack> stacks = new ArrayList<>();

        int firstX = -1;
        int firstY = -1;
        int width = inventory.getWidth();

        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);

            if (stack.isEmpty()) {
                continue;
            }

            int x = i % width;
            int y = i / width;

            if (firstX == -1) {
                firstX = x;
                firstY = y;
            }

            if (x - firstX >= 2
                    || y - firstY >= 2
                    || x < firstX
                    || y < firstY) {
                return ItemStack.EMPTY;
            }

            if (!isValidIngredient(stack)) {
                return ItemStack.EMPTY;
            }

            stacks.add(stack);
        }

        for (CeramicBrickType type : CeramicBrickType.VALUES) {
            ItemStack result = type.getRecipe(stacks);

            if (!result.isEmpty()) {
                return result;
            }
        }

        return ItemStack.EMPTY;
    }

    private boolean isValidIngredient(ItemStack stack) {
        return stack.is(BotanyBlockRegistration.CERAMIC.get().asItem())
                || stack.is(BotanyBlockRegistration.CERAMIC_PATTERN.get().asItem())
                || stack.getItem() instanceof ItemCeramicBrick
                || stack.is(BotanyItemRegistration.CERAMIC_MISC.get());
    }

    @Override
    public ItemStack assemble(
            CraftingContainer inventory,
            RegistryAccess registries
    ) {
        return getCraftingResult(inventory);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 2 && height >= 2;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return cached.copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.create();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer inventory) {
        return NonNullList.withSize(
                inventory.getContainerSize(),
                ItemStack.EMPTY
        );
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BotanyRecipeRegistration.CERAMIC_TILE_SERIALIZER.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}
