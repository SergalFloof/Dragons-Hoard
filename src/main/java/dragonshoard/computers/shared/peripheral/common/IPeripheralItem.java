package dragonshoard.computers.shared.peripheral.common;

import dragonshoard.computers.shared.peripheral.PeripheralType;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public interface IPeripheralItem
{
    PeripheralType getPeripheralType( @Nonnull ItemStack stack );
}
