package dragonshoard.computers.shared.network;

import io.netty.buffer.ByteBuf;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class ComputerCraftPacket
{
    // Packet types
    // To server
    public static final byte TurnOn = 1;
    public static final byte Reboot = 2;
    public static final byte Shutdown = 3;
    public static final byte QueueEvent = 4;
    public static final byte RequestComputerUpdate = 5;
    public static final byte SetLabel = 6;
    public static final byte RequestTileEntityUpdate = 9;

    // To client
    public static final byte ComputerChanged = 7;
    public static final byte ComputerDeleted = 8;

    // Packet data
    public byte m_packetType;
    public String[] m_dataString;
    public int[] m_dataInt;
    public byte[][] m_dataByte;
    public CompoundTag m_dataNBT;

    public ComputerCraftPacket()
    {
        m_packetType = 0;
        m_dataString = null;
        m_dataInt = null;
        m_dataByte = null;
        m_dataNBT = null;
    }

    public void toBytes(ByteBuf buffer)
    {
        buffer.writeByte(m_packetType);

        buffer.writeByte(
            m_dataString != null ? m_dataString.length : 0
        );

        buffer.writeByte(
            m_dataInt != null ? m_dataInt.length : 0
        );

        buffer.writeInt(
            m_dataByte != null ? m_dataByte.length : 0
        );

        // Strings
        if (m_dataString != null)
        {
            for (String value : m_dataString)
            {
                if (value != null)
                {
                    byte[] bytes = value.getBytes(StandardCharsets.UTF_8);

                    buffer.writeBoolean(true);
                    buffer.writeInt(bytes.length);
                    buffer.writeBytes(bytes);
                }
                else
                {
                    buffer.writeBoolean(false);
                }
            }
        }

        // Integers
        if (m_dataInt != null)
        {
            for (int value : m_dataInt)
            {
                buffer.writeInt(value);
            }
        }

        // Byte arrays
        if (m_dataByte != null)
        {
            for (byte[] bytes : m_dataByte)
            {
                if (bytes != null)
                {
                    buffer.writeInt(bytes.length);
                    buffer.writeBytes(bytes);
                }
                else
                {
                    buffer.writeInt(0);
                }
            }
        }

        // NBT data
        if (m_dataNBT != null)
        {
            try
            {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                NbtIo.writeCompressed(m_dataNBT, output);

                byte[] bytes = output.toByteArray();

                buffer.writeBoolean(true);
                buffer.writeInt(bytes.length);
                buffer.writeBytes(bytes);
            }
            catch (IOException exception)
            {
                buffer.writeBoolean(false);
            }
        }
        else
        {
            buffer.writeBoolean(false);
        }
    }

    public void fromBytes(ByteBuf buffer)
    {
        m_packetType = buffer.readByte();

        int stringCount = buffer.readUnsignedByte();
        int intCount = buffer.readUnsignedByte();
        int byteArrayCount = buffer.readInt();

        // Strings
        if (stringCount == 0)
        {
            m_dataString = null;
        }
        else
        {
            m_dataString = new String[stringCount];

            for (int i = 0; i < stringCount; i++)
            {
                if (buffer.readBoolean())
                {
                    int length = buffer.readInt();

                    if (length < 0 || length > buffer.readableBytes())
                    {
                        throw new IllegalArgumentException(
                            "Invalid packet string length: " + length
                        );
                    }

                    byte[] bytes = new byte[length];
                    buffer.readBytes(bytes);

                    m_dataString[i] = new String(
                        bytes,
                        StandardCharsets.UTF_8
                    );
                }
            }
        }

        // Integers
        if (intCount == 0)
        {
            m_dataInt = null;
        }
        else
        {
            m_dataInt = new int[intCount];

            for (int i = 0; i < intCount; i++)
            {
                m_dataInt[i] = buffer.readInt();
            }
        }

        // Byte arrays
        if (byteArrayCount < 0 || byteArrayCount > buffer.readableBytes() / 4)
        {
            throw new IllegalArgumentException(
                "Invalid packet byte-array count: " + byteArrayCount
            );
        }

        if (byteArrayCount == 0)
        {
            m_dataByte = null;
        }
        else
        {
            m_dataByte = new byte[byteArrayCount][];

            for (int i = 0; i < byteArrayCount; i++)
            {
                int length = buffer.readInt();

                if (length < 0 || length > buffer.readableBytes())
                {
                    throw new IllegalArgumentException(
                        "Invalid packet byte-array length: " + length
                    );
                }

                if (length > 0)
                {
                    m_dataByte[i] = new byte[length];
                    buffer.readBytes(m_dataByte[i]);
                }
            }
        }

        // NBT data
        if (buffer.readBoolean())
        {
            int length = buffer.readInt();

            if (length < 0 || length > buffer.readableBytes())
            {
                throw new IllegalArgumentException(
                    "Invalid packet NBT length: " + length
                );
            }

            byte[] bytes = new byte[length];
            buffer.readBytes(bytes);

            try
            {
                ByteArrayInputStream input = new ByteArrayInputStream(bytes);
                m_dataNBT = NbtIo.readCompressed(input);
            }
            catch (IOException exception)
            {
                m_dataNBT = null;
            }
        }
        else
        {
            m_dataNBT = null;
        }
    }

    /**
     * Determines whether this packet requires the player to be interacting
     * with the target.
     */
    public boolean requiresContainer()
    {
        return m_packetType != RequestComputerUpdate
            && m_packetType != RequestTileEntityUpdate;
    }
}