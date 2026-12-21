package dragonshoard.computers.shared.util;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.peripheral.IPeripheral;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public class PeripheralUtil
{
    public static IPeripheral getPeripheral(
        Level world,
        BlockPos pos,
        Direction side
    )
    {
        int y = pos.getY();

        if (y >= world.getMinBuildHeight()
            && y < world.getMaxBuildHeight()
            && !world.isClientSide)
        {
            return DragonsComputers.getPeripheralAt(world, pos, side);
        }

        return null;
    }
}