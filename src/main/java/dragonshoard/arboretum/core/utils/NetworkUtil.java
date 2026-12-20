package dragonshoard.arboretum.core.utils;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketServer;
import dragonshoard.arboretum.core.network.PacketHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.common.util.FakePlayer;

public class NetworkUtil {

    public static <P extends IForestryPacketClient> void sendNetworkPacket(
            P packet, BlockPos pos, net.minecraft.world.level.Level level) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;

        for (ServerPlayer player : serverLevel.players()) {
        	if (player.chunkPosition().x == chunkX
        	        && player.chunkPosition().z == chunkZ) {
        	    sendToPlayer(packet, player);
        	}
        }
    }

    public static void sendToPlayer(IForestryPacketClient packet, Player player) {
        if (!(player instanceof ServerPlayer serverPlayer) || player instanceof FakePlayer) {
            return;
        }

        PacketHandler.sendPacket(packet, serverPlayer);
    }

    public static void inventoryChangeNotify(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.containerMenu.broadcastChanges();
        }
    }

    public static void sendToServer(IForestryPacketServer packet) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        Preconditions.checkNotNull(
                connection,
                "Tried to send packet before client connection exists.");

        PacketHandler.sendPacketToServer(packet);
    }
}