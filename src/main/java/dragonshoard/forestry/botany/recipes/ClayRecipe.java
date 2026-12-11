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

public class ClayRecipe extends CustomRecipe {

    public ClayRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    private int getPigmentColor(CraftingContainer crafting) {
        int clayBalls = 0;
        int pigmentColor = -1;

        for (int slot = 0; slot < crafting.getContainerSize(); slot++) {
            ItemStack stack = crafting.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }

            if (stack.is(Items.CLAY_BALL)) {
                clayBalls++;
            } else if (stack.is(ItemRegistration.BOTANY_PIGMENT.get())
                    && pigmentColor < 0) {
                pigmentColor = stack.getDamageValue();
            } else {
                return -1;
            }
        }

        if (clayBalls != 3
                || pigmentColor < 0
                || pigmentColor >= EnumFlowerColor.VALUES.length) {
            return -1;
        }

        return pigmentColor;
    }

    @Override
    public boolean matches(CraftingContainer crafting, Level level) {
        return getPigmentColor(crafting) >= 0;
    }

    @Override
    public ItemStack assemble(CraftingContainer crafting, RegistryAccess registries) {
        int color = getPigmentColor(crafting);
        if (color < 0) {
            return ItemStack.EMPTY;
        }

        ItemStack result = new ItemStack(ItemRegistration.BOTANY_CLAY.get());
        result.setDamageValue(color);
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
        return RecipeRegistration.BOTANY_CLAY.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}
