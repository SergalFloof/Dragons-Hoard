package dan200.computercraft.shared.peripheral.common;

import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.shared.common.IDirectionalTile;
import dan200.computercraft.shared.peripheral.PeripheralType;

import net.minecraft.core.Direction;

public interface IPeripheralTile extends IDirectionalTile
{
    PeripheralType getPeripheralType();

    IPeripheral getPeripheral(Direction side);

    String getLabel();
}