package dragonshoard.computers.shared.pocket.recipes;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.pocket.IPocketUpgrade;
import dragonshoard.computers.shared.computer.core.ComputerFamily;
import dragonshoard.computers.shared.pocket.items.ItemPocketComputer;
import dragonshoard.computers.shared.pocket.items.PocketComputerItemFactory;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

public class PocketComputerUpgradeRecipe extends CustomRecipe
{
    public static final RecipeSerializer<PocketComputerUpgradeRecipe> SERIALIZER =
        new SimpleCraftingRecipeSerializer<>(PocketComputerUpgradeRecipe::new);

    public PocketComputerUpgradeRecipe(
        ResourceLocation id,
        CraftingBookCategory category
    )
    {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer inventory, Level level)
    {
        return !assemble(inventory, level.registryAccess()).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingContainer inventory, RegistryAccess registryAccess)
    {
        // Find the pocket computer in the crafting grid.
        ItemStack computer = ItemStack.EMPTY;
        int computerX = -1;
        int computerY = -1;

        for (int y = 0; y < inventory.getHeight(); ++y)
        {
            for (int x = 0; x < inventory.getWidth(); ++x)
            {
                ItemStack item = inventory.getItem(x + y * inventory.getWidth());

                if (!item.isEmpty() && item.getItem() instanceof ItemPocketComputer)
                {
                    computer = item;
                    computerX = x;
                    computerY = y;
                    break;
                }
            }

            if (!computer.isEmpty())
            {
                break;
            }
        }

        if (computer.isEmpty())
        {
            return ItemStack.EMPTY;
        }

        ItemPocketComputer itemComputer = (ItemPocketComputer) computer.getItem();

        // A computer which already has an upgrade cannot be upgraded again.
        if (itemComputer.getUpgrade(computer) != null)
        {
            return ItemStack.EMPTY;
        }

        // Find the upgrade directly above the computer.
        IPocketUpgrade upgrade = null;

        for (int y = 0; y < inventory.getHeight(); ++y)
        {
            for (int x = 0; x < inventory.getWidth(); ++x)
            {
                ItemStack item = inventory.getItem(x + y * inventory.getWidth());

                if (x == computerX && y == computerY)
                {
                    continue;
                }
                else if (x == computerX && y == computerY - 1)
                {
                    upgrade = DragonsComputers.getPocketUpgrade(item);

                    if (upgrade == null)
                    {
                        return ItemStack.EMPTY;
                    }
                }
                else if (!item.isEmpty())
                {
                    return ItemStack.EMPTY;
                }
            }
        }

        if (upgrade == null)
        {
            return ItemStack.EMPTY;
        }

        // Preserve the computer's existing properties.
        ComputerFamily family = itemComputer.getFamily(computer);
        int computerID = itemComputer.getComputerID(computer);
        String label = itemComputer.getLabel(computer);
        int colour = itemComputer.getColour(computer);

        return PocketComputerItemFactory.create(
            computerID,
            label,
            colour,
            family,
            upgrade
        );
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width >= 2 && height >= 2;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess)
    {
        return PocketComputerItemFactory.create(
            -1,
            null,
            -1,
            ComputerFamily.Normal,
            null
        );
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return SERIALIZER;
    }
}