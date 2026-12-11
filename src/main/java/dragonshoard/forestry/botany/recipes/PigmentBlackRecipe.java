package dragonshoard.forestry.botany.recipes;

import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.registration.RecipeRegistration;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class PigmentBlackRecipe extends CustomRecipe {

    public PigmentBlackRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    private boolean hasIngredients(CraftingContainer crafting) {
        int pigments = 0;
        int blackDyes = 0;

        for (int slot = 0; slot < crafting.getContainerSize(); slot++) {
            ItemStack stack = crafting.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }

            if (stack.is(ItemRegistration.BOTANY_PIGMENT.get())) {
                pigments++;
            } else if (stack.is(Items.BLACK_DYE)) {
                blackDyes++;
            } else {
                return false;
            }
        }

        return pigments == 2 && blackDyes == 1;
    }

    @Override
    public boolean matches(CraftingContainer crafting, Level level) {
        return hasIngredients(crafting);
    }

    @Override
    public ItemStack assemble(CraftingContainer crafting, RegistryAccess registries) {
        if (!hasIngredients(crafting)) {
            return ItemStack.EMPTY;
        }

        ItemStack result = new ItemStack(ItemRegistration.BOTANY_PIGMENT.get(), 2);
        result.setDamageValue(EnumFlowerColor.Black.ordinal());
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 2 && height >= 2;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.create();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer crafting) {
        return NonNullList.withSize(crafting.getContainerSize(), ItemStack.EMPTY);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistration.BOTANY_PIGMENT_BLACK.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}
