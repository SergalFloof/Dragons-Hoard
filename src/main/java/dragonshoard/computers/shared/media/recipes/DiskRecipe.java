package dragonshoard.computers.shared.media.recipes;

import dragonshoard.computers.shared.media.items.ItemDiskLegacy;
import dragonshoard.computers.shared.registry.RecipeRegistration;
import dragonshoard.computers.shared.util.Colour;
import dragonshoard.computers.shared.util.ColourTracker;
import dragonshoard.computers.shared.util.ColourUtils;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import net.minecraftforge.common.ForgeHooks;

import javax.annotation.Nonnull;

public class DiskRecipe extends CustomRecipe
{
    public DiskRecipe(ResourceLocation id, CraftingBookCategory category)
    {
        super(id, category);
    }

    @Override
    public boolean matches(
        @Nonnull CraftingContainer inventory,
        @Nonnull Level level
    )
    {
        boolean paperFound = false;
        boolean redstoneFound = false;

        for (int i = 0; i < inventory.getContainerSize(); ++i)
        {
            ItemStack stack = inventory.getItem(i);

            if (stack.isEmpty())
            {
                continue;
            }

            if (stack.is(Items.PAPER))
            {
                if (paperFound)
                {
                    return false;
                }

                paperFound = true;
            }
            else if (stack.is(Items.REDSTONE))
            {
                if (redstoneFound)
                {
                    return false;
                }

                redstoneFound = true;
            }
            else if (ColourUtils.getStackColour(stack) < 0)
            {
                return false;
            }
        }

        return redstoneFound && paperFound;
    }

    @Nonnull
    @Override
    public ItemStack assemble(
        @Nonnull CraftingContainer inventory,
        @Nonnull RegistryAccess registryAccess
    )
    {
        ColourTracker tracker = new ColourTracker();

        for (int i = 0; i < inventory.getContainerSize(); ++i)
        {
            ItemStack stack = inventory.getItem(i);

            if (stack.isEmpty())
            {
                continue;
            }

            if (!stack.is(Items.PAPER) && !stack.is(Items.REDSTONE))
            {
                int index = ColourUtils.getStackColour(stack);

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

        int resultColour = tracker.hasColour()
            ? tracker.getColour()
            : Colour.Blue.getHex();

        return ItemDiskLegacy.createFromIDAndColour(
            -1,
            null,
            resultColour
        );
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width >= 2 && height >= 2;
    }

    @Nonnull
    @Override
    public ItemStack getResultItem(@Nonnull RegistryAccess registryAccess)
    {
        return ItemDiskLegacy.createFromIDAndColour(
            -1,
            null,
            Colour.Blue.getHex()
        );
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return RecipeRegistration.DISK.get();
    }

    @Override
    public boolean isSpecial()
    {
        return true;
    }

    @Nonnull
    @Override
    public net.minecraft.core.NonNullList<ItemStack> getRemainingItems(
        @Nonnull CraftingContainer inventory
    )
    {
        net.minecraft.core.NonNullList<ItemStack> results =
            net.minecraft.core.NonNullList.withSize(
                inventory.getContainerSize(),
                ItemStack.EMPTY
            );

        for (int i = 0; i < results.size(); ++i)
        {
            ItemStack stack = inventory.getItem(i);
            results.set(i, ForgeHooks.getCraftingRemainingItem(stack));
        }

        return results;
    }
}