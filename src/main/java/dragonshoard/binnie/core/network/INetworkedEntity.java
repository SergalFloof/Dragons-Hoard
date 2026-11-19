package dragonshoard.binnie.core.network;

import dragonshoard.binnie.core.network.packet.PacketPayload;

public interface INetworkedEntity {
	void writeToPacket(final PacketPayload p0);

	void readFromPacket(final PacketPayload p0);
}
