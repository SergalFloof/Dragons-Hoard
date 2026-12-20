package dragonshoard.computers.shared.peripheral.common;

import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.api.peripheral.IPeripheralProvider;
import dragonshoard.computers.shared.computer.blocks.ComputerPeripheral;
import dragonshoard.computers.shared.computer.blocks.TileComputerBase;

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