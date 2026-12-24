package dragonshoard.core.network;

@FunctionalInterface
public interface IPayloadWriter {
  void write(PacketBufferBC paramPacketBufferBC);
}
