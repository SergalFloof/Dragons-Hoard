
package dragonshoard.arboretum.core.network;

import java.io.IOException;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IStreamable {

    void writeData(PacketBufferForestry data);

    @OnlyIn(Dist.CLIENT)
    void readData(PacketBufferForestry data) throws IOException;
}
