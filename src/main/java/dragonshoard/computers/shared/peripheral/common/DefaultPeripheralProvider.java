package dan200.computercraft.shared.peripheral.common;

import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.IPeripheralProvider;
import dan200.computercraft.shared.computer.blocks.ComputerPeripheral;
import dan200.computercraft.shared.computer.blocks.TileComputerBase;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class DefaultPeripheralProvider implements IPeripheralProvider
{
    public DefaultPeripheralProvider()
    {
    }

    @Nullable
    @Override
    public IPeripheral getPeripheral(
        @Nonnull Level world,
        @Nonnull BlockPos pos,
        @Nonnull Direction side
    )
    {
        BlockEntity tile = world.getBlockEntity(pos);

        if (tile == null)
        {
            return null;
        }

        // Handle our peripherals.
        if (tile instanceof IPeripheralTile peripheralTile)
        {
            return peripheralTile.getPeripheral(side);
        }

        // Handle our computers.
        if (tile instanceof TileComputerBase computerTile)
        {
            var computer = computerTile.createServerComputer();

            if (computer != null)
            {
                return new ComputerPeripheral("computer", computer);
            }
        }

        return null;
    }
}