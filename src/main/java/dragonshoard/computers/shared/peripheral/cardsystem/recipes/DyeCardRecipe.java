package dragonshoard.computers.shared.peripheral.cardsystem.recipes;

import dragonshoard.computers.shared.peripheral.cardsystem.ItemCard;
import dragonshoard.computers.shared.registry.ItemRegistration;
import dragonshoard.computers.shared.registry.RecipeRegistration;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import net.minecraftforge.common.ForgeHooks;

public class DyeCardRecipe extends CustomRecipe
{
    public DyeCardRecipe(ResourceLocation id, CraftingBookCategory category)
    {
        super(id, category);
    }

    private boolean isCorrectCard(ItemStack stack)
    {
        String recipePath = getId().getPath();

        if (recipePath.equals("dye_rfid_card"))
        {
            return stack.is(ItemRegistration.RFID_CARD.get());
        }

        if (recipePath.equals("dye_magnetic_card"))
        {
            return stack.is(ItemRegistration.MAGNETIC_CARD.get());
        }

        return false;
    }

    private ItemStack getCardResult()
    {
        String recipePath = getId().getPath();

        if (recipePath.equals("dye_rfid_card"))
        {
            return new ItemStack(ItemRegistration.RFID_CARD.get());
        }

        if (recipePath.equals("dye_magnetic_card"))
        {
            return new ItemStack(ItemRegistration.MAGNETIC_CARD.get());
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingContainer inventory, Level level)
    {
        int cards = 0;
        int dyes = 0;

        for (int i = 0; i < inventory.getContainerSize(); ++i)
        {
            ItemStack stack = inventory.getItem(i);

            if (stack.isEmpty())
            {
                continue;
            }

            if (isCorrectCard(stack))
            {
                if (++cards > 1)
                {
                    return false;
                }
            }
            else if (stack.getItem() instanceof DyeItem)
            {
                if (++dyes > 1)
                {
                    return false;
                }
            }
            else
            {
                return false;
            }
        }

        return cards == 1 && dyes == 1;
    }

    @Override
    public ItemStack assemble(
        CraftingContainer inventory,
        RegistryAccess registryAccess
    )
    {
        ItemStack card = ItemStack.EMPTY;
        DyeItem dye = null;

        for (int i = 0; i < inventory.getContainerSize(); ++i)
        {
            ItemStack stack = inventory.getItem(i);

            if (stack.isEmpty())
            {
                continue;
            }

            if (isCorrectCard(stack))
            {
                card = stack;
            }
            else if (stack.getItem() instanceof DyeItem)
            {
                dye = (DyeItem) stack.getItem();
            }
        }

        if (card.isEmpty() || dye == null)
        {
            return ItemStack.EMPTY;
        }

        ItemStack result = card.copy();
        ItemCard.setColor(result, dye.getDyeColor().getId());

        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width * height >= 2;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess)
    {
        return getCardResult();
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return RecipeRegistration.DYE_CARD.get();
    }

    @Override
    public boolean isSpecial()
    {
        return true;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer inventory)
    {
        NonNullList<ItemStack> results =
            NonNullList.withSize(inventory.getContainerSize(), ItemStack.EMPTY);

        for (int i = 0; i < results.size(); ++i)
        {
            results.set(i, ForgeHooks.getCraftingRemainingItem(inventory.getItem(i)));
        }

        return results;
    }
}
