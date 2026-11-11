
package dragonshoard.forestry.core.network.packets;

import java.io.IOException;

import net.minecraft.world.entity.player.Player;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;

@SideOnly(Side.CLIENT)
public class PacketHandlerDummyClient extends PacketHandlerDummy implements IForestryPacketHandlerClient {

    public static final PacketHandlerDummyClient INSTANCE = new PacketHandlerDummyClient();

    private PacketHandlerDummyClient() {
    }

    @Override
    public void onPacketData(PacketBufferForestry data, Player player) throws IOException {
        // Intentionally empty.
    }
}
