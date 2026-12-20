package dragonshoard.computers.shared.media.recipes;

import dragonshoard.computers.shared.media.items.ItemPrintout;
import dragonshoard.computers.shared.registry.RecipeRegistration;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import net.minecraftforge.common.ForgeHooks;

public class PrintoutRecipe extends CustomRecipe
{
    public PrintoutRecipe(ResourceLocation id, CraftingBookCategory category)
    {
        super(id, category);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width >= 3 && height >= 3;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess)
    {
        return ItemPrintout.createMultipleFromTitleAndText(null, null, null);
    }

    @Override
    public boolean matches(CraftingContainer inventory, Level level)
    {
        return !assemble(inventory, level.registryAccess()).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingContainer inventory, RegistryAccess registryAccess)
    {
        int numPages = 0;
        int numPrintouts = 0;

        ItemStack[] printouts = new ItemStack[inventory.getContainerSize()];

        boolean stringFound = false;
        boolean leatherFound = false;
        boolean printoutFound = false;

        for (int y = 0; y < inventory.getHeight(); ++y)
        {
            for (int x = 0; x < inventory.getWidth(); ++x)
            {
                ItemStack stack = inventory.getItem(x + y * inventory.getWidth());

                if (!stack.isEmpty())
                {
                    Item item = stack.getItem();

                    if (item instanceof ItemPrintout &&
                        ItemPrintout.getType(stack) != ItemPrintout.Type.Book)
                    {
                        printouts[numPrintouts] = stack;
                        numPages += ItemPrintout.getPageCount(stack);
                        numPrintouts++;
                        printoutFound = true;
                    }
                    else if (item == Items.PAPER)
                    {
                        printouts[numPrintouts] = stack;
                        numPages++;
                        numPrintouts++;
                    }
                    else if (item == Items.STRING && !stringFound)
                    {
                        stringFound = true;
                    }
                    else if (item == Items.LEATHER && !leatherFound)
                    {
                        leatherFound = true;
                    }
                    else
                    {
                        return ItemStack.EMPTY;
                    }
                }
            }
        }

        if (numPages <= ItemPrintout.MAX_PAGES &&
            stringFound &&
            printoutFound &&
            numPrintouts >= (leatherFound ? 1 : 2))
        {
            String[] text = new String[numPages * ItemPrintout.LINES_PER_PAGE];
            String[] colours = new String[numPages * ItemPrintout.LINES_PER_PAGE];

            int line = 0;

            for (int printout = 0; printout < numPrintouts; ++printout)
            {
                ItemStack stack = printouts[printout];

                if (stack.getItem() instanceof ItemPrintout)
                {
                    String[] pageText = ItemPrintout.getText(stack);
                    String[] pageColours = ItemPrintout.getColours(stack);

                    for (int pageLine = 0; pageLine < pageText.length; ++pageLine)
                    {
                        text[line] = pageText[pageLine];
                        colours[line] = pageColours[pageLine];
                        line++;
                    }
                }
                else
                {
                    for (int pageLine = 0; pageLine < ItemPrintout.LINES_PER_PAGE; ++pageLine)
                    {
                        text[line] = "";
                        colours[line] = "";
                        line++;
                    }
                }
            }

            String title = null;

            if (printouts[0].getItem() instanceof ItemPrintout)
            {
                title = ItemPrintout.getTitle(printouts[0]);
            }

            if (leatherFound)
            {
                return ItemPrintout.createBookFromTitleAndText(title, text, colours);
            }
            else
            {
                return ItemPrintout.createMultipleFromTitleAndText(title, text, colours);
            }
        }

        return ItemStack.EMPTY;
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

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return RecipeRegistration.PRINTOUT.get();
    }
}