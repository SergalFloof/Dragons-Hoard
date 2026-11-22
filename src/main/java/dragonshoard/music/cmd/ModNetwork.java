package dragonshoard.music.cmd;

import java.util.Optional;

import dragonshoard.DragonsHoard;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {

    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL =
            NetworkRegistry.newSimpleChannel(
                    new ResourceLocation(DragonsHoard.MOD_ID, "main"),
                    () -> PROTOCOL_VERSION,
                    PROTOCOL_VERSION::equals,
                    PROTOCOL_VERSION::equals
            );

    private static boolean registered = false;

    private ModNetwork() {
    }

    public static void register() {
        if (registered) {
            return;
        }

        CHANNEL.registerMessage(
                0,
                PacketRecordCraft.class,
                PacketRecordCraft::encode,
                PacketRecordCraft::new,
                PacketRecordCraft::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        registered = true;
    }
}