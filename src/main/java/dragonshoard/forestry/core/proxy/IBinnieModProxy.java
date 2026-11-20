package dragonshoard.forestry.core.proxy;

import dragonshoard.binnie.core.gui.IBinnieGUID;
import dragonshoard.binnie.core.network.packet.MessageBase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;


public interface IBinnieModProxy extends IProxyCore {
	void openGui(final IBinnieGUID p0, final Player p1, final BlockPos pos);

	void sendToAll(final MessageBase p0);

	void sendToPlayer(final MessageBase p0, final Player p1);

	void sendToServer(final MessageBase p0);
}
