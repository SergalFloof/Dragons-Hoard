package dragonshoard.computers.shared.util;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;

public class ImpostorShapelessRecipe extends ShapelessRecipe
{
    public ImpostorShapelessRecipe(
        ResourceLocation id,
        @Nonnull String group,
        @Nonnull ItemStack result,
        NonNullList<Ingredient> ingredients
    )
    {
        super(
            id,
            group,
            CraftingBookCategory.MISC,
            result,
            ingredients
        );
    }

    @Override
    public boolean matches(CraftingContainer container, Level level)
    {
        return false;
    }

    @Nonnull
    @Override
    public ItemStack assemble(
        CraftingContainer container,
        RegistryAccess registryAccess
    )
    {
        return ItemStack.EMPTY;
    }
}