package dragonshoard.computers.shared.common;

import dragonshoard.computers.shared.util.Colour;
import dragonshoard.computers.shared.util.ColourTracker;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

public class ColourableRecipe extends CustomRecipe
{
    public static final RecipeSerializer<ColourableRecipe> SERIALIZER =
        new SimpleCraftingRecipeSerializer<>(ColourableRecipe::new);

    public ColourableRecipe(
        ResourceLocation id,
        CraftingBookCategory category
    )
    {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer inventory, Level level)
    {
        boolean hasColourable = false;
        boolean hasDye = false;

        for (int i = 0; i < inventory.getContainerSize(); i++)
        {
            ItemStack stack = inventory.getItem(i);

            if (stack.isEmpty())
            {
                continue;
            }

            if (stack.getItem() instanceof IColouredItem)
            {
                if (hasColourable)
                {
                    return false;
                }

                hasColourable = true;
            }
            else if (getDyeColour(stack) >= 0)
            {
                hasDye = true;
            }
            else
            {
                return false;
            }
        }

        return hasColourable && hasDye;
    }

    @Override
    public ItemStack assemble(
        CraftingContainer inventory,
        RegistryAccess registryAccess
    )
    {
        ItemStack colourable = ItemStack.EMPTY;
        ColourTracker tracker = new ColourTracker();

        for (int i = 0; i < inventory.getContainerSize(); i++)
        {
            ItemStack stack = inventory.getItem(i);

            if (stack.isEmpty())
            {
                continue;
            }

            if (stack.getItem() instanceof IColouredItem)
            {
                colourable = stack;
            }
            else
            {
                int index = getDyeColour(stack);

                if (index < 0)
                {
                    continue;
                }

                Colour colour = Colour.values()[index];

                tracker.addColour(
                    colour.getR(),
                    colour.getG(),
                    colour.getB()
                );
            }
        }

        if (colourable.isEmpty() || !tracker.hasColour())
        {
            return ItemStack.EMPTY;
        }

        ItemStack result = colourable.copy();

        return ((IColouredItem) result.getItem()).setColour(
            result,
            tracker.getColour()
        );
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width >= 2 && height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return SERIALIZER;
    }

    private static int getDyeColour(ItemStack stack)
    {
        if (!(stack.getItem() instanceof DyeItem dye))
        {
            return -1;
        }

        DyeColor colour = dye.getDyeColor();

        // Preserve the original ComputerCraft Colour enum ordering.
        return switch (colour)
        {
            case BLACK -> 0;
            case RED -> 1;
            case GREEN -> 2;
            case BROWN -> 3;
            case BLUE -> 4;
            case PURPLE -> 5;
            case CYAN -> 6;
            case LIGHT_GRAY -> 7;
            case GRAY -> 8;
            case PINK -> 9;
            case LIME -> 10;
            case YELLOW -> 11;
            case LIGHT_BLUE -> 12;
            case MAGENTA -> 13;
            case ORANGE -> 14;
            case WHITE -> 15;
        };
    }
}