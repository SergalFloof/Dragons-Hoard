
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
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.registration.RecipeRegistration;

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

        int minX = inventory.getWidth();
        int minY = inventory.getHeight();
        int maxX = -1;
        int maxY = -1;

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }

            int x = slot % inventory.getWidth();
            int y = slot / inventory.getWidth();

            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            maxX = Math.max(maxX, x);
            maxY = Math.max(maxY, y);

            if (!isValidIngredient(stack)) {
                return ItemStack.EMPTY;
            }
        }

        // All legacy ceramic patterns fit inside a 2x2 crafting footprint.
        // Allow the footprint to be placed anywhere on a 3x3 crafting grid.
        if (maxX < 0 || maxX - minX > 1 || maxY - minY > 1) {
            return ItemStack.EMPTY;
        }

        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                ItemStack stack = inventory.getItem(y * inventory.getWidth() + x);
                if (!stack.isEmpty()) {
                    stacks.add(stack);
                }
            }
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
    	return stack.is(BlockRegistration.BOTANY_CERAMIC.get().asItem())
    	        || stack.is(BlockRegistration.BOTANY_CERAMIC_PATTERN.get().asItem())
    	        || stack.getItem() instanceof ItemCeramicBrick
    	        || stack.is(ItemRegistration.BOTANY_CERAMIC_MISC.get());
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
    	return RecipeRegistration.BOTANY_CERAMIC_TILE.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}
