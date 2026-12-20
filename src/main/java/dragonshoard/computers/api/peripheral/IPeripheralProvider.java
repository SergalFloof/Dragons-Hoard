package dragonshoard.computers.api.peripheral;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

@FunctionalInterface
public interface IPeripheralProvider
{
    @Nullable
    IPeripheral getPeripheral(
        @Nonnull Level world,
        @Nonnull BlockPos pos,
        @Nonnull Direction side
    );
}