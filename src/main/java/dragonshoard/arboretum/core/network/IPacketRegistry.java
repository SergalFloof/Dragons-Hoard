
package dragonshoard.arboretum.core.network;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IPacketRegistry {

    void registerPacketsServer();

    @OnlyIn(Dist.CLIENT)
    void registerPacketsClient();
}
