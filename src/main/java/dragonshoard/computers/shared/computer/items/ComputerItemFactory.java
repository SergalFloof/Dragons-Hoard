package dragonshoard.computers.shared.computer.items;

import dragonshoard.computers.shared.computer.blocks.IComputerTile;
import dragonshoard.computers.shared.computer.core.ComputerFamily;
import dragonshoard.computers.shared.computer.core.IComputer;
import dragonshoard.computers.shared.registry.BlockRegistration;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public class ComputerItemFactory
{
    @Nonnull
    public static ItemStack create(IComputerTile computerTile)
    {
        IComputer computer = computerTile.getComputer();

        if (computer != null)
        {
            String label = computer.getLabel();
            int id = (label != null) ? computer.getID() : -1;

            return create(id, label, computerTile.getFamily());
        }

        return create(-1, null, computerTile.getFamily());
    }

    @Nonnull
    public static ItemStack create(int id, String label, ComputerFamily family)
    {
        ItemComputer computer =
            (ItemComputer) 	BlockRegistration.COMPUTER.get().asItem();

        ItemCommandComputer commandComputer =
            (ItemCommandComputer) BlockRegistration.COMMAND_COMPUTER.get().asItem();

        switch (family)
        {
            case Normal:
            case Advanced:
                return computer.create(id, label, family);

            case Command:
                return commandComputer.create(id, label, family);

            default:
                return ItemStack.EMPTY;
        }
    }
}