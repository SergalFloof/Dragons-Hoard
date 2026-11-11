package forestry.core.network;

public interface IForestryPacketServer extends IForestryPacket {
	@Override
	PacketIdServer getPacketId();
}
