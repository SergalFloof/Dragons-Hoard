package dragonshoard.core.network;

import java.nio.charset.StandardCharsets;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;

public class PacketBufferBC extends FriendlyByteBuf {

    private int readPartialOffset = 8;
    private int readPartialCache;

    private int writePartialIndex = -1;
    private int writePartialOffset;
    private int writePartialCache;

    public PacketBufferBC(ByteBuf wrapped) {
        super(wrapped);
    }

    public static PacketBufferBC asPacketBufferBc(ByteBuf buffer) {
        if (buffer instanceof PacketBufferBC packetBuffer) {
            return packetBuffer;
        }

        return new PacketBufferBC(buffer);
    }

    public static PacketBufferBC write(IPayloadWriter writer) {
        PacketBufferBC buffer = new PacketBufferBC(Unpooled.buffer());
        writer.write(buffer);
        return buffer;
    }

    @Override
    public PacketBufferBC clear() {
        super.clear();

        readPartialOffset = 8;
        readPartialCache = 0;

        writePartialIndex = -1;
        writePartialOffset = 0;
        writePartialCache = 0;

        return this;
    }

    private void writePartialBitsBegin() {
        if (writePartialIndex == -1 || writePartialOffset == 8) {
            writePartialIndex = writerIndex();
            writePartialOffset = 0;
            writePartialCache = 0;
            writeByte(0);
        }
    }

    private void readPartialBitsBegin() {
        if (readPartialOffset == 8) {
            readPartialOffset = 0;
            readPartialCache = readUnsignedByte();
        }
    }

    @Override
    public PacketBufferBC writeBoolean(boolean value) {
        writePartialBitsBegin();

        int toWrite = (value ? 1 : 0) << writePartialOffset;
        writePartialCache |= toWrite;
        writePartialOffset++;

        setByte(writePartialIndex, writePartialCache);

        return this;
    }

    @Override
    public boolean readBoolean() {
        readPartialBitsBegin();

        int offset = 1 << readPartialOffset++;
        return (readPartialCache & offset) == offset;
    }

    public PacketBufferBC writeFixedBits(int value, int length) {
        if (length <= 0 || length > 32) {
            throw new IllegalArgumentException(
                    "Invalid bit length: " + length
            );
        }

        writePartialBitsBegin();

        if (writePartialOffset > 0) {
            int availableBits = 8 - writePartialOffset;

            if (availableBits >= length) {
                int mask = (1 << length) - 1;
                writePartialCache |= (value & mask) << writePartialOffset;
                setByte(writePartialIndex, writePartialCache);
                writePartialOffset += length;
                return this;
            }

            int mask = (1 << availableBits) - 1;
            int shift = length - availableBits;
            int bitsToWrite = (value >>> shift) & mask;

            writePartialCache |= bitsToWrite << writePartialOffset;
            setByte(writePartialIndex, writePartialCache);

            writePartialCache = 0;
            writePartialOffset = 8;
            length -= availableBits;
        }

        while (length >= 8) {
            writePartialBitsBegin();

            int byteToWrite = (value >>> (length - 8)) & 0xFF;
            setByte(writePartialIndex, byteToWrite);

            writePartialCache = 0;
            writePartialOffset = 8;
            length -= 8;
        }

        if (length > 0) {
            writePartialBitsBegin();

            int mask = (1 << length) - 1;
            writePartialCache = value & mask;
            setByte(writePartialIndex, writePartialCache);
            writePartialOffset = length;
        }

        return this;
    }

    public int readFixedBits(int length) {
        if (length <= 0 || length > 32) {
            throw new IllegalArgumentException(
                    "Invalid bit length: " + length
            );
        }

        readPartialBitsBegin();

        int value = 0;

        if (readPartialOffset > 0) {
            int availableBits = 8 - readPartialOffset;

            if (availableBits >= length) {
                int mask = (1 << length) - 1;
                value = (readPartialCache >>> readPartialOffset) & mask;
                readPartialOffset += length;
                return value;
            }

            value = readPartialCache >>> readPartialOffset;

            readPartialCache = 0;
            readPartialOffset = 8;
            length -= availableBits;
        }

        while (length >= 8) {
            readPartialBitsBegin();

            length -= 8;
            value <<= 8;
            value |= readPartialCache;

            readPartialOffset = 8;
        }

        if (length > 0) {
            readPartialBitsBegin();

            int mask = (1 << length) - 1;

            value <<= length;
            value |= readPartialCache & mask;

            readPartialOffset = length;
        }

        return value;
    }

    public PacketBufferBC writeEnumValue(Enum<?> value) {
        Enum<?>[] constants = value.getDeclaringClass().getEnumConstants();

        if (constants == null) {
            throw new IllegalArgumentException(
                    "Not an enum: " + value.getClass()
            );
        }

        if (constants.length == 0) {
            throw new IllegalArgumentException(
                    "Cannot write an enum without values."
            );
        }

        if (constants.length > 1) {
            writeFixedBits(value.ordinal(), Mth.ceillog2(constants.length));
        }

        return this;
    }

    public <E extends Enum<E>> E readEnumValue(Class<E> enumClass) {
        E[] constants = enumClass.getEnumConstants();

        if (constants == null) {
            throw new IllegalArgumentException(
                    "Not an enum: " + enumClass
            );
        }

        if (constants.length == 0) {
            throw new IllegalArgumentException(
                    "Cannot read an enum without values."
            );
        }

        if (constants.length == 1) {
            return constants[0];
        }

        int length = Mth.ceillog2(constants.length);
        int index = readFixedBits(length);

        if (index >= constants.length) {
            throw new IllegalArgumentException(
                    "Invalid enum ordinal: " + index
            );
        }

        return constants[index];
    }

    public <E extends Enum<E>> E func_179257_a(Class<E> enumClass) {
        return readEnumValue(enumClass);
    }

    public String readString() {
        int length = readVarInt();

        if (length < 0 || length > readableBytes()) {
            throw new IllegalArgumentException(
                    "Invalid string length: " + length
            );
        }

        byte[] bytes = new byte[length];
        readBytes(bytes);

        return new String(bytes, StandardCharsets.UTF_8);
    }
}