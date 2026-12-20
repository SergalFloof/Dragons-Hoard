package dragonshoard.arboretum.core.network;

/**
 * A packet sent from the server to the client
 */
public interface IForestryPacketClient extends IForestryPacket {
	@Override
	PacketIdClient getPacketId();
}
