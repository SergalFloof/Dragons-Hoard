package dragonshoard.arboretum.core.network;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.List;

import dragonshoard.arboretum.api.climate.IClimateState;
import dragonshoard.arboretum.core.climate.AbsentClimateState;
import dragonshoard.arboretum.core.climate.ClimateStateHelper;
import dragonshoard.core.network.CorePacketBuffer;
import io.netty.buffer.ByteBuf;

public class PacketBufferForestry extends CorePacketBuffer {

    public PacketBufferForestry(ByteBuf wrapped) {
		super(wrapped);
	}

	public void writeStreamable(@Nullable Object object) {
        if (object instanceof IStreamable streamable) {
            writeBoolean(true);
            streamable.writeData(this);
        } else {
            writeBoolean(false);
        }
    }

    public void writeStreamable(@Nullable IStreamable streamable) {
        if (streamable != null) {
            writeBoolean(true);
            streamable.writeData(this);
        } else {
            writeBoolean(false);
        }
    }

    @Nullable
    public <T extends IStreamable> T readStreamable(IStreamableFactory<T> factory)
            throws IOException {
        return readBoolean() ? factory.create(this) : null;
    }

    public <T extends IStreamable> void writeStreamables(
            @Nullable List<T> streamables) {
        if (streamables == null) {
            writeVarInt(0);
            return;
        }

        writeVarInt(streamables.size());
        for (T streamable : streamables) {
            writeStreamable(streamable);
        }
    }

    public <T extends IStreamable> void readStreamables(
            List<T> outputList,
            IStreamableFactory<T> factory) throws IOException {
        outputList.clear();
        int length = readVarInt();

        for (int i = 0; i < length; i++) {
            T streamable = readStreamable(factory);
            if (streamable != null) {
                outputList.add(streamable);
            }
        }
    }

    public interface IStreamableFactory<T extends IStreamable> {
        T create(PacketBufferForestry data) throws IOException;
    }

    public void writeClimateState(IClimateState climateState) {
        if (climateState.isPresent()) {
            writeBoolean(true);
            writeFloat(climateState.getTemperature());
            writeFloat(climateState.getHumidity());
            writeBoolean(climateState.isMutable());
        } else {
            writeBoolean(false);
        }
    }

    public IClimateState readClimateState() {
        if (readBoolean()) {
            float temperature = readFloat();
            float humidity = readFloat();
            boolean mutable = readBoolean();
            return ClimateStateHelper.of(temperature, humidity, mutable);
        }

        return AbsentClimateState.INSTANCE;
    }
}