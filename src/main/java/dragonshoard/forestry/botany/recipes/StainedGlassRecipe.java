package dragonshoard.forestry.botany.recipes;

import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.registration.RecipeRegistration;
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
import net.minecraft.world.level.block.Blocks;

public class StainedGlassRecipe extends CustomRecipe {

    private static final int[] GLASS_SLOTS = {1, 3, 5, 7};

    public StainedGlassRecipe(
            ResourceLocation id,
            CraftingBookCategory category
    ) {
        super(id, category);
    }

    private int getPigmentColor(CraftingContainer crafting) {
        if (crafting.getWidth() != 3 || crafting.getHeight() != 3) {
            return -1;
        }

        ItemStack pigment = crafting.getItem(4);
        if (!pigment.is(ItemRegistration.BOTANY_PIGMENT.get())) {
            return -1;
        }

        int color = pigment.getDamageValue();
        if (color < 0 || color >= EnumFlowerColor.VALUES.length) {
            return -1;
        }

        for (int slot : GLASS_SLOTS) {
            if (!crafting.getItem(slot).is(Blocks.GLASS.asItem())) {
                return -1;
            }
        }

        for (int slot : new int[] {0, 2, 6, 8}) {
            if (!crafting.getItem(slot).isEmpty()) {
                return -1;
            }
        }

        return color;
    }

    @Override
    public boolean matches(CraftingContainer crafting, Level level) {
        return getPigmentColor(crafting) >= 0;
    }

    @Override
    public ItemStack assemble(
            CraftingContainer crafting,
            RegistryAccess registries
    ) {
        int color = getPigmentColor(crafting);
        if (color < 0) {
            return ItemStack.EMPTY;
        }

        ItemStack result = new ItemStack(
                ItemRegistration.BOTANY_STAINED_GLASS.get(),
                4
        );
        result.setDamageValue(color);
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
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
        return NonNullList.withSize(
                crafting.getContainerSize(),
                ItemStack.EMPTY
        );
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistration.BOTANY_STAINED_GLASS.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}
