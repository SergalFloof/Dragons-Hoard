package dragonshoard.computers.shared.peripheral.cardsystem;

import dragonshoard.computers.api.lua.ILuaContext;
import dragonshoard.computers.api.lua.LuaException;
import dragonshoard.computers.api.peripheral.IComputerAccess;
import dragonshoard.computers.api.peripheral.IPeripheral;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class MagneticReaderPeripheral implements IPeripheral
{
    private final TileMagneticReader m_reader;

    public MagneticReaderPeripheral(TileMagneticReader reader)
    {
        m_reader = reader;
    }

    @Nonnull
    @Override
    public String getType()
    {
        return "mag card reader";
    }

    @Nonnull
    @Override
    public String[] getMethodNames()
    {
        return new String[] {
            "beginWrite",
            "cancelWrite",
            "isWaiting",
            "setInsertCardLight"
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
                return m_reader.beginWrite(arguments);

            case 1:
                m_reader.cancelWrite();
                return null;

            case 2:
                return new Object[] {
                    m_reader.isWaiting()
                };

            case 3:
                m_reader.setInsertCardLight(arguments);
                return null;

            default:
                return null;
        }
    }

    @Override
    public void attach(@Nonnull IComputerAccess computer)
    {
        m_reader.attach(computer);
    }

    @Override
    public void detach(@Nonnull IComputerAccess computer)
    {
        m_reader.detach(computer);
    }

    @Override
    public boolean equals(@Nullable IPeripheral other)
    {
        return other instanceof MagneticReaderPeripheral
            && ((MagneticReaderPeripheral) other).m_reader == m_reader;
    }
}