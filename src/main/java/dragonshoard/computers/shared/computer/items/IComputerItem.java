package dragonshoard.computers.shared.computer.items;

import dragonshoard.computers.shared.computer.core.ComputerFamily;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public interface IComputerItem
{
    int getComputerID( @Nonnull ItemStack stack );
    String getLabel( @Nonnull ItemStack stack );
    ComputerFamily getFamily( @Nonnull ItemStack stack );
}
