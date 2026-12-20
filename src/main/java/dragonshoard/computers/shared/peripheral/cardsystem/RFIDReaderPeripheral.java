package dragonshoard.computers.shared.peripheral.cardsystem;

import dragonshoard.computers.api.lua.ILuaContext;
import dragonshoard.computers.api.lua.LuaException;
import dragonshoard.computers.api.peripheral.IComputerAccess;
import dragonshoard.computers.api.peripheral.IPeripheral;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class RFIDReaderPeripheral implements IPeripheral
{
    private final TileRFIDReader m_reader;

    public RFIDReaderPeripheral(TileRFIDReader reader)
    {
        m_reader = reader;
    }

    @Nonnull
    @Override
    public String getType()
    {
        return "rfid reader";
    }

    @Nonnull
    @Override
    public String[] getMethodNames()
    {
        return new String[] {
            "scan",
            "getProgress",
            "isScanning"
        };
    }

    @Override
    public Object[] callMethod(
        @Nonnull IComputerAccess computer,
        @Nonnull ILuaContext context,
        int method,
        @Nonnull Object[] arguments
    ) throws LuaException
    {
        switch (method)
        {
            case 0:
                return m_reader.scan(computer, arguments);

            case 1:
                return new Object[] {
                    m_reader.getProgress()
                };

            case 2:
                return new Object[] {
                    m_reader.isScanning()
                };

            default:
                return null;
        }
    }

    @Override
    public void detach(@Nonnull IComputerAccess computer)
    {
        m_reader.detach(computer);
    }

    @Override
    public boolean equals(@Nullable IPeripheral other)
    {
        return other instanceof RFIDReaderPeripheral
            && ((RFIDReaderPeripheral) other).m_reader == m_reader;
    }
}