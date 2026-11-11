package dragonshoard.forestry.core.network;

import java.io.IOException;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public interface IStreamable {
	void writeData(PacketBufferForestry data);

	@SideOnly(Side.CLIENT)
	void readData(PacketBufferForestry data) throws IOException;
}
