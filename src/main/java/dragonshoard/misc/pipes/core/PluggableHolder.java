
package dragonshoard.misc.pipes.core;

import dragonshoard.api.core.InvalidInputDataException;
import dragonshoard.api.pipes.core.IPipeHolder;
import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.pluggable.PipePluggable;
import dragonshoard.api.pipes.pluggable.PluggableDefinition;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public final class PluggableHolder {

    public static final int ID_REMOVE_PLUG = 0;
    public static final int ID_UPDATE_PLUG = 1;
    public static final int ID_CREATE_PLUG = 2;

    public final IPipeHolder holder;
    public final Direction side;

    public PipePluggable pluggable;

    public PluggableHolder(IPipeHolder holder, Direction side) {
        this.holder = holder;
        this.side = side;
    }

    public CompoundTag writeToNbt() {
        CompoundTag nbt = new CompoundTag();

        if (pluggable != null) {
            nbt.putString(
                    "id",
                    pluggable.definition.identifier.toString()
            );
            nbt.put("data", pluggable.writeToNbt());
        }

        return nbt;
    }

    public void readFromNbt(CompoundTag nbt) {
        if (nbt == null || nbt.isEmpty()) {
            removePluggable();
            return;
        }

        String id = nbt.getString("id");
        ResourceLocation identifier = ResourceLocation.tryParse(id);

        if (identifier == null) {
            throw new IllegalArgumentException(
                    "Invalid pluggable identifier: " + id
            );
        }

        PluggableDefinition definition =
                PipeApi.pluggableRegistry.getDefinition(identifier);

        if (definition == null) {
            throw new IllegalStateException(
                    "Unknown pluggable id: " + identifier
            );
        }

        removePluggable();

        pluggable = definition.readFromNbt(
                holder,
                side,
                nbt.getCompound("data")
        );
    }

    public void writeCreationPayload(FriendlyByteBuf buffer) {
        if (pluggable == null) {
            buffer.writeByte(ID_REMOVE_PLUG);
            return;
        }

        buffer.writeByte(ID_CREATE_PLUG);
        buffer.writeResourceLocation(
                pluggable.definition.identifier
        );
        pluggable.writeCreationPayload(buffer);
    }

    public void readCreationPayload(FriendlyByteBuf buffer)
            throws InvalidInputDataException {
        int id = buffer.readUnsignedByte();

        if (id == ID_REMOVE_PLUG) {
            removePluggable();
            return;
        }

        if (id != ID_CREATE_PLUG) {
            throw new InvalidInputDataException(
                    "Invalid pluggable creation ID: " + id
            );
        }

        ResourceLocation identifier = buffer.readResourceLocation();

        PluggableDefinition definition =
                PipeApi.pluggableRegistry.getDefinition(identifier);

        if (definition == null) {
            throw new InvalidInputDataException(
                    "Unknown remote pluggable: " + identifier
            );
        }

        removePluggable();

        pluggable = definition.loadFromBuffer(
                holder,
                side,
                buffer
        );
    }

    public void writePayload(FriendlyByteBuf buffer) {
        if (pluggable == null) {
            buffer.writeByte(ID_REMOVE_PLUG);
            return;
        }

        buffer.writeByte(ID_UPDATE_PLUG);
        pluggable.writePayload(buffer, null);
    }

    public void readPayload(FriendlyByteBuf buffer) throws java.io.IOException {
        int id = buffer.readUnsignedByte();

        if (id == ID_REMOVE_PLUG) {
            removePluggable();
            return;
        }

        if (id != ID_UPDATE_PLUG) {
            throw new InvalidInputDataException(
                    "Unknown pluggable update ID: " + id
            );
        }

        if (pluggable == null) {
            throw new InvalidInputDataException(
                    "Received pluggable update without a pluggable"
            );
        }

        throw new UnsupportedOperationException(
                "Pluggable payload decoding requires a NetworkEvent.Context"
        );
    }

    public void onTick() {
        if (pluggable != null) {
            pluggable.onTick();
        }
    }

    public void removePluggable() {
        if (pluggable != null) {
            pluggable.onRemove();
            pluggable = null;
        }
    }
}
