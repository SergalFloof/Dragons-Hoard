package dan200.computercraft.shared.computer.items;

import dan200.computercraft.shared.computer.core.ComputerFamily;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public interface IComputerItem
{
    int getComputerID( @Nonnull ItemStack stack );
    String getLabel( @Nonnull ItemStack stack );
    ComputerFamily getFamily( @Nonnull ItemStack stack );
}
