package dragonshoard.computers.shared.peripheral.diskdrive;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class ContainerDiskDrive extends AbstractContainerMenu
{
    private final TileDiskDrive diskDrive;

    public ContainerDiskDrive(
        @Nullable MenuType<?> menuType,
        int containerId,
        Inventory playerInventory,
        TileDiskDrive diskDrive
    )
    {
        super(menuType, containerId);

        this.diskDrive = diskDrive;

        // Disk drive slot
        addSlot(new Slot(diskDrive, 0, 8 + 4 * 18, 35));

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

    public TileDiskDrive getDiskDrive()
    {
        return diskDrive;
    }

    @Override
    public boolean stillValid(Player player)
    {
        return diskDrive.isUsableByPlayer(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex)
    {
        ItemStack empty = ItemStack.EMPTY;

        Slot slot = slots.get(slotIndex);

        if (slot == null || !slot.hasItem())
        {
            return empty;
        }

        ItemStack stack = slot.getItem();
        ItemStack originalStack = stack.copy();

        if (slotIndex == 0)
        {
            // Move the disk into the player's inventory.
            if (!moveItemStackTo(stack, 1, 37, true))
            {
                return empty;
            }
        }
        else
        {
            // Move an item into the disk drive.
            if (!moveItemStackTo(stack, 0, 1, false))
            {
                return empty;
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
}