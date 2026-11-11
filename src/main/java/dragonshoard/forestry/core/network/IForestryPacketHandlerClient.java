package dragonshoard.forestry.core.network;

import java.io.IOException;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public interface IForestryPacketHandlerClient extends IForestryPacketHandler {
	void onPacketData(PacketBufferForestry data, Player player) throws IOException;
}
