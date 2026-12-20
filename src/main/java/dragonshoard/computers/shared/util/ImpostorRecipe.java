package dragonshoard.computers.shared.util;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import javax.annotation.Nonnull;

public class ImpostorRecipe extends ShapedRecipe
{
    public ImpostorRecipe(
        ResourceLocation id,
        @Nonnull String group,
        int width,
        int height,
        CraftingBookCategory category,
        net.minecraft.core.NonNullList<Ingredient> ingredients,
        @Nonnull ItemStack result
    )
    {
        super(id, group, category, width, height, ingredients, result);
    }

    @Override
    public boolean matches(CraftingContainer container, Level level)
    {
        return false;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess)
    {
        return ItemStack.EMPTY;
    }
}