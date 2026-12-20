
package dragonshoard.arboretum.core.proxy;

import net.minecraftforge.fml.DistExecutor;

public final class Proxies {

    public static ProxyCommon common = DistExecutor.safeRunForDist(
            () -> ProxyClient::new,
            () -> ProxyCommon::new
    );

    

    private Proxies() {
    }
}
