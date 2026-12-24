
package dragonshoard.core.util;

import dragonshoard.api.core.BCLog;
import dragonshoard.core.network.MessageManager;
import dragonshoard.core.network.PacketBufferBC;
import dragonshoard.core.util.data.DelayedList;

import com.mojang.authlib.GameProfile;

import io.netty.buffer.ByteBuf;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.network.NetworkEvent;

public final class MessageUtil {

    private static final DelayedList<Runnable> DELAYED_SERVER_TASKS =
            DelayedList.createConcurrent();

    private static final DelayedList<Runnable> DELAYED_CLIENT_TASKS =
            DelayedList.createConcurrent();

    private MessageUtil() {
    }

    public static void doDelayedServer(Runnable task) {
        doDelayedServer(1, task);
    }

    public static void doDelayedServer(int delay, Runnable task) {
        DELAYED_SERVER_TASKS.add(delay, task);
    }

    public static void doDelayedClient(Runnable task) {
        doDelayedClient(1, task);
    }

    public static void doDelayedClient(int delay, Runnable task) {
        DELAYED_CLIENT_TASKS.add(delay, task);
    }

    public static void postServerTick() {
        for (Runnable runnable : DELAYED_SERVER_TASKS.advance()) {
            runnable.run();
        }
    }

    public static void postClientTick() {
        for (Runnable runnable : DELAYED_CLIENT_TASKS.advance()) {
            runnable.run();
        }
    }

    public static <T> void sendToAllWatching(
            Level level,
            BlockPos pos,
            T message
    ) {
        if (level instanceof ServerLevel serverLevel) {
            MessageManager.sendToAllTrackingChunk(
                    message,
                    serverLevel,
                    pos
            );
        }
    }

    public static <T> void sendToPlayers(
            Iterable<? extends Player> players,
            T message
    ) {
        for (Player player : players) {
            if (player instanceof ServerPlayer serverPlayer) {
                MessageManager.sendTo(message, serverPlayer);
            }
        }
    }

    public static void writeBooleanArray(
            FriendlyByteBuf buffer,
            boolean[] values
    ) {
        PacketBufferBC bcBuffer = PacketBufferBC.asPacketBufferBc(buffer);

        for (boolean value : values) {
            bcBuffer.writeBoolean(value);
        }
    }

    public static boolean[] readBooleanArray(
            FriendlyByteBuf buffer,
            int length
    ) {
        boolean[] values = new boolean[length];
        readBooleanArray(buffer, values);
        return values;
    }

    public static void readBooleanArray(
            FriendlyByteBuf buffer,
            boolean[] into
    ) {
        PacketBufferBC bcBuffer = PacketBufferBC.asPacketBufferBc(buffer);

        for (int i = 0; i < into.length; i++) {
            into[i] = bcBuffer.readBoolean();
        }
    }

    public static void writeBlockPosArray(
            FriendlyByteBuf buffer,
            BlockPos[] positions
    ) {
        boolean[] exists = new boolean[positions.length];

        for (int i = 0; i < positions.length; i++) {
            exists[i] = positions[i] != null;
        }

        writeBooleanArray(buffer, exists);

        for (BlockPos pos : positions) {
            if (pos != null) {
                writeBlockPos(buffer, pos);
            }
        }
    }

    public static BlockPos[] readBlockPosArray(
            FriendlyByteBuf buffer,
            int length
    ) {
        BlockPos[] positions = new BlockPos[length];
        boolean[] exists = readBooleanArray(buffer, length);

        for (int i = 0; i < length; i++) {
            if (exists[i]) {
                positions[i] = readBlockPos(buffer);
            }
        }

        return positions;
    }

    public static void writeBlockPos(
            FriendlyByteBuf buffer,
            BlockPos pos
    ) {
        buffer.writeVarInt(pos.getX());
        buffer.writeVarInt(pos.getY());
        buffer.writeVarInt(pos.getZ());
    }

    public static BlockPos readBlockPos(FriendlyByteBuf buffer) {
        return new BlockPos(
                buffer.readVarInt(),
                buffer.readVarInt(),
                buffer.readVarInt()
        );
    }

    public static void writeVec3d(
            FriendlyByteBuf buffer,
            Vec3 vec
    ) {
        buffer.writeDouble(vec.x);
        buffer.writeDouble(vec.y);
        buffer.writeDouble(vec.z);
    }

    public static Vec3 readVec3d(FriendlyByteBuf buffer) {
        return new Vec3(
                buffer.readDouble(),
                buffer.readDouble(),
                buffer.readDouble()
        );
    }

    public static void writeGameProfile(
            FriendlyByteBuf buffer,
            GameProfile profile
    ) {
        if (profile != null && profile.getId() != null
                && profile.getName() != null) {
            buffer.writeBoolean(true);
            buffer.writeUUID(profile.getId());
            buffer.writeUtf(profile.getName(), 256);
        } else {
            buffer.writeBoolean(false);
        }
    }

    public static GameProfile readGameProfile(
            FriendlyByteBuf buffer
    ) {
        if (!buffer.readBoolean()) {
            return null;
        }

        UUID uuid = buffer.readUUID();
        String name = buffer.readUtf(256);

        return new GameProfile(uuid, name);
    }

    public static void writeBlockState(
            FriendlyByteBuf buffer,
            BlockState state
    ) {
        ResourceLocation blockId =
                BuiltInRegistries.BLOCK.getKey(state.getBlock());

        buffer.writeResourceLocation(blockId);

        Map<Property<?>, Comparable<?>> properties =
                state.getValues();

        buffer.writeVarInt(properties.size());

        for (Map.Entry<Property<?>, Comparable<?>> entry
                : properties.entrySet()) {
            Property<?> property = entry.getKey();

            buffer.writeUtf(property.getName());
            buffer.writeUtf(getPropertyValueName(property, entry.getValue()));
        }
    }

    public static BlockState readBlockState(
            FriendlyByteBuf buffer
    ) {
        ResourceLocation blockId = buffer.readResourceLocation();
        Block block = BuiltInRegistries.BLOCK.get(blockId);

        if (block == null) {
            throw new IllegalArgumentException(
                    "Unknown block in network data: " + blockId
            );
        }

        BlockState state = block.defaultBlockState();
        int propertyCount = buffer.readVarInt();

        if (propertyCount < 0
                || propertyCount > state.getProperties().size()) {
            throw new IllegalArgumentException(
                    "Invalid block state property count: " + propertyCount
            );
        }

        for (int i = 0; i < propertyCount; i++) {
            String propertyName = buffer.readUtf(256);
            String valueName = buffer.readUtf(256);

            Property<?> property =
                    state.getBlock().getStateDefinition()
                            .getProperty(propertyName);

            if (property == null) {
                throw new IllegalArgumentException(
                        "Unknown property " + propertyName
                                + " for block " + blockId
                );
            }

            state = setPropertyValue(state, property, valueName);
        }

        return state;
    }

    private static String getPropertyValueName(
            Property<?> property,
            Comparable<?> value
    ) {
        return getPropertyValueNameTyped(property, value);
    }

    private static <T extends Comparable<T>> String getPropertyValueNameTyped(
            Property<T> property,
            Comparable<?> value
    ) {
        @SuppressWarnings("unchecked")
        T typedValue = (T) value;

        return property.getName(typedValue);
    }

    private static BlockState setPropertyValue(
            BlockState state,
            Property<?> property,
            String value
    ) {
        return setPropertyValueTyped(state, property, value);
    }

    private static <T extends Comparable<T>> BlockState setPropertyValueTyped(
            BlockState state,
            Property<T> property,
            String value
    ) {
        return property.getValue(value)
                .map(parsed -> state.setValue(property, parsed))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid value " + value
                                + " for property " + property.getName()
                ));
    }

    public static void writeEnumOrNull(
            ByteBuf buffer,
            Enum<?> value
    ) {
        PacketBufferBC bcBuffer =
                PacketBufferBC.asPacketBufferBc(buffer);

        if (value == null) {
            bcBuffer.writeBoolean(false);
        } else {
            bcBuffer.writeBoolean(true);
            bcBuffer.writeEnumValue(value);
        }
    }

    public static <E extends Enum<E>> E readEnumOrNull(
            ByteBuf buffer,
            Class<E> enumClass
    ) {
        PacketBufferBC bcBuffer =
                PacketBufferBC.asPacketBufferBc(buffer);

        return bcBuffer.readBoolean()
                ? bcBuffer.readEnumValue(enumClass)
                : null;
    }

    public static <E extends Enum<E>> void writeEnumSet(
            ByteBuf buffer,
            Set<E> set,
            Class<E> enumClass
    ) {
        PacketBufferBC bcBuffer =
                PacketBufferBC.asPacketBufferBc(buffer);

        E[] constants = enumClass.getEnumConstants();

        if (constants == null) {
            throw new IllegalArgumentException(
                    "Not an enum type " + enumClass
            );
        }

        for (E value : constants) {
            bcBuffer.writeBoolean(set.contains(value));
        }
    }

    public static <E extends Enum<E>> EnumSet<E> readEnumSet(
            ByteBuf buffer,
            Class<E> enumClass
    ) {
        PacketBufferBC bcBuffer =
                PacketBufferBC.asPacketBufferBc(buffer);

        E[] constants = enumClass.getEnumConstants();

        if (constants == null) {
            throw new IllegalArgumentException(
                    "Not an enum type " + enumClass
            );
        }

        EnumSet<E> set = EnumSet.noneOf(enumClass);

        for (E value : constants) {
            if (bcBuffer.readBoolean()) {
                set.add(value);
            }
        }

        return set;
    }

    public static void sendReturnMessage(
            NetworkEvent.Context context,
            Object reply
    ) {
        ServerPlayer sender = context.getSender();

        if (sender != null) {
            MessageManager.sendTo(reply, sender);
        } else {
            MessageManager.sendToServer(reply);
        }
    }

    public static FriendlyByteBuf asPacketBuffer(ByteBuf buffer) {
        return PacketBufferBC.asPacketBufferBc(buffer);
    }

    public static void ensureEmpty(
            ByteBuf buffer,
            boolean throwError,
            String extra
    ) {
        int readableBytes = buffer.readableBytes();

        if (readableBytes <= 0) {
            return;
        }

        int readerIndex = buffer.readerIndex();
        int writerIndex = buffer.writerIndex();

        byte[] selection = new byte[writerIndex];
        buffer.getBytes(0, selection);

        StringBuilder dump = new StringBuilder("\n");

        for (int offset = 0; offset < selection.length; offset += 20) {
            int end = Math.min(offset + 20, selection.length);

            for (int i = offset; i < end; i++) {
                dump.append(String.format("%02X", selection[i] & 0xFF));

                if (i + 1 == readerIndex) {
                    dump.append('#');
                } else {
                    dump.append(' ');
                }
            }

            for (int i = end; i < offset + 20; i++) {
                dump.append("   ");
            }

            dump.append("| ");

            for (int i = offset; i < end; i++) {
                char character = (char) selection[i];

                if (character < ' ' || character > '~') {
                    character = ' ';
                }

                dump.append(character);
            }

            dump.append('\n');
        }

        dump.append("-- ").append(readableBytes);

        IllegalStateException exception = new IllegalStateException(
                "Did not fully read the data! [" + extra + "]" + dump
        );

        if (throwError) {
            throw exception;
        }

        BCLog.logger.warn(exception);
        buffer.clear();
    }
}
