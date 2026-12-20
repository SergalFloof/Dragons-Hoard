package dragonshoard.computers.shared.peripheral.printer;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import dragonshoard.computers.shared.util.ColourUtils;
import net.minecraft.world.item.Items;
import dragonshoard.computers.shared.media.items.ItemPrintout;

import javax.annotation.Nullable;

public class ContainerPrinter extends AbstractContainerMenu
{
    private final TilePrinter printer;

    public ContainerPrinter(
        @Nullable MenuType<?> menuType,
        int containerId,
        Inventory playerInventory,
        TilePrinter printer
    )
    {
        super(menuType, containerId);

        this.printer = printer;

        // Ink slot
        addSlot(new Slot(printer, 0, 13, 35));

        // Input tray
        for (int i = 0; i < 6; i++)
        {
            addSlot(new Slot(
                printer,
                i + 1,
                61 + i * 18,
                22
            ));
        }

        // Output tray
        for (int i = 0; i < 6; i++)
        {
            addSlot(new Slot(
                printer,
                i + 7,
                61 + i * 18,
                49
            ));
        }

        // Player inventory
        for (int row = 0; row < 3; row++)
        {
            for (int column = 0; column < 9; column++)
            {
                addSlot(new Slot(
                    playerInventory,
                    column + row * 9 + 9,
                    8 + column * 18,
                    84 + row * 18
                ));
            }
        }

        // Hotbar
        for (int column = 0; column < 9; column++)
        {
            addSlot(new Slot(
                playerInventory,
                column,
                8 + column * 18,
                142
            ));
        }
    }

    public TilePrinter getPrinter()
    {
        return printer;
    }

    @Override
    public boolean stillValid(Player player)
    {
        return printer.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex)
    {
        ItemStack empty = ItemStack.EMPTY;

        if (slotIndex < 0 || slotIndex >= slots.size())
        {
            return empty;
        }

        Slot slot = slots.get(slotIndex);

        if (slot == null || !slot.hasItem())
        {
            return empty;
        }

        ItemStack stack = slot.getItem();
        ItemStack originalStack = stack.copy();

        if (slotIndex < 13)
        {
            // Printer to player inventory
            if (!moveItemStackTo(stack, 13, 49, true))
            {
                return empty;
            }
        }
        else
        {
            // Player inventory to printer
            if (ColourUtils.getStackColour(stack) >= 0)
            {
                if (!moveItemStackTo(stack, 0, 1, false))
                {
                    return empty;
                }
            }
            else if (stack.getItem() == Items.PAPER
                || (stack.getItem() instanceof ItemPrintout
                    && ItemPrintout.getType(stack) == ItemPrintout.Type.Single))
            {
                if (!moveItemStackTo(stack, 1, 7, false))
                {
                    return empty;
                }
            }
        }

        if (stack.isEmpty())
        {
            slot.set(ItemStack.EMPTY);
        }
        else
        {
            slot.setChanged();
        }

        if (stack.getCount() == originalStack.getCount())
        {
            return empty;
        }

        slot.onTake(player, stack);

        return originalStack;
    }
    
    public boolean isPrinting()
    {
        return printer.isPrinting();
    }
}