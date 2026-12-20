
package dragonshoard.arboretum.core.owner;

import java.util.Optional;
import java.util.UUID;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;

import com.mojang.authlib.GameProfile;

public class GameProfileDataSerializer implements EntityDataSerializer<Optional<GameProfile>> {

    public static final GameProfileDataSerializer INSTANCE = new GameProfileDataSerializer();

    public static void register() {
        EntityDataSerializers.registerSerializer(INSTANCE);
    }

    private GameProfileDataSerializer() {
    }

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    @Override
    public void write(FriendlyByteBuf buffer, Optional<GameProfile> value) {
        if (value.isEmpty()) {
            buffer.writeBoolean(false);
            return;
        }

        GameProfile gameProfile = value.get();

        buffer.writeBoolean(true);
        buffer.writeUUID(gameProfile.getId());
        buffer.writeUtf(gameProfile.getName());
    }

    @Override
    public Optional<GameProfile> read(FriendlyByteBuf buffer) {
        if (!buffer.readBoolean()) {
            return Optional.empty();
        }

        UUID uuid = buffer.readUUID();
        String name = buffer.readUtf(1024);

        return Optional.of(new GameProfile(uuid, name));
    }

    @Override
    public EntityDataAccessor<Optional<GameProfile>> createAccessor(int id) {
        return new EntityDataAccessor<>(id, this);
    }

    @Override
    public Optional<GameProfile> copy(Optional<GameProfile> value) {
        return value;
    }
}
