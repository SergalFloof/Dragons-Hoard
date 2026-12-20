package dan200.computercraft.shared.peripheral.common;

import dan200.computercraft.shared.peripheral.PeripheralType;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public interface IPeripheralItem
{
    PeripheralType getPeripheralType( @Nonnull ItemStack stack );
}
