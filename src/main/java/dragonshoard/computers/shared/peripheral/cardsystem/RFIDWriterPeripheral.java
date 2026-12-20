package dragonshoard.computers.shared.peripheral.cardsystem;

import dragonshoard.computers.api.lua.ILuaContext;
import dragonshoard.computers.api.lua.LuaException;
import dragonshoard.computers.api.peripheral.IComputerAccess;
import dragonshoard.computers.api.peripheral.IPeripheral;

import javax.annotation.Nonnull;

import static dragonshoard.computers.core.apis.ArgumentHelper.getString;

public class RFIDWriterPeripheral implements IPeripheral
{
    private static final int MAX_DATA_LENGTH = 80;
    private static final int MAX_LABEL_LENGTH = 20;

    private final TileRFIDWriter m_writer;

    public RFIDWriterPeripheral(TileRFIDWriter writer)
    {
        m_writer = writer;
    }

    @Nonnull
    @Override
    public String getType()
    {
        return "rfid_writer";
    }

    @Nonnull
    @Override
    public String[] getMethodNames()
    {
    	return new String[] {
    		    "encode",
    		    "isPresent",
    		    "getProgress",
    		    "isCoded",
    		    "erase"
    		};
    }

    @Override
    public Object[] callMethod(
        @Nonnull IComputerAccess computer,
        @Nonnull ILuaContext context,
        int method,
        @Nonnull Object[] args
    ) throws LuaException
    {
        switch (method)
        {
            case 0:
            {
                // encode(data, label)

                String data = getString(args, 0);
                String label = getString(args, 1);

                if (data.length() > MAX_DATA_LENGTH)
                {
                    throw new LuaException(
                        "RFID data cannot exceed 80 characters"
                    );
                }

                if (label.length() > MAX_LABEL_LENGTH)
                {
                    throw new LuaException(
                        "RFID label cannot exceed 20 characters"
                    );
                }

                if (!m_writer.canEncode())
                {
                    throw new LuaException(
                        "No blank RFID card available"
                    );
                }

                m_writer.encode(computer, data, label);

                return null;
            }

            case 1:
            {
                // isPresent

                return new Object[] {
                    m_writer.isPresent()
                };
            }

            case 2:
            {
                // getProgress

                return new Object[] {
                    m_writer.getProgress()
                };
            }

            case 3:
            {
                // isCoded

                return new Object[] {
                    m_writer.isCoded()
                };
            }
            
            case 4:
            {
                // erase

                return new Object[] {
                    m_writer.erase()
                };
            }

            default:
            {
                return null;
            }
        }
    }

    @Override
    public void detach(@Nonnull IComputerAccess computer)
    {
        m_writer.detach(computer);
    }

    @Override
    public boolean equals(IPeripheral other)
    {
        if (other instanceof RFIDWriterPeripheral)
        {
            RFIDWriterPeripheral otherWriter =
                (RFIDWriterPeripheral) other;

            return otherWriter.m_writer == this.m_writer;
        }

        return false;
    }
}