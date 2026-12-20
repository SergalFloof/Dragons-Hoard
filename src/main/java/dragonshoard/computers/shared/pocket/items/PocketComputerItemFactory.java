package dan200.computercraft.shared.pocket.items;

import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.shared.computer.core.ComputerFamily;
import dan200.computercraft.shared.registry.ItemRegistration;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public class PocketComputerItemFactory
{
    @Nonnull
    public static ItemStack create( int id, String label, int colour, ComputerFamily family, IPocketUpgrade upgrade )
    {
        ItemPocketComputer computer = ItemRegistration.POCKET_COMPUTER.get();
        switch( family )
        {
            case Normal:
            case Advanced:
            {
                return computer.create( id, label, colour, family, upgrade );
            }
        }
        return ItemStack.EMPTY;
    }
}
