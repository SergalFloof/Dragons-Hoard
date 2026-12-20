package dragonshoard.computers.shared.peripheral.common;

import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.shared.common.IDirectionalTile;
import dragonshoard.computers.shared.peripheral.PeripheralType;

import net.minecraft.core.Direction;

public interface IPeripheralTile extends IDirectionalTile
{
    PeripheralType getPeripheralType();

    IPeripheral getPeripheral(Direction side);

    String getLabel();
}