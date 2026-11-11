package dragonshoard.forestry.core.network;

public abstract class ForestryPacket implements IForestryPacket {

    protected abstract void writeData(PacketBufferForestry data);
}