
package dragonshoard.arboretum.core.network;

import java.io.IOException;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IStreamableGui {

    void writeGuiData(PacketBufferForestry data);

    @OnlyIn(Dist.CLIENT)
    void readGuiData(PacketBufferForestry data) throws IOException;
}
