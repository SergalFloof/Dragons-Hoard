
package dragonshoard.forestry.core.proxy;

import net.minecraftforge.fml.DistExecutor;

public final class Proxies {

    public static ProxyCommon common = DistExecutor.safeRunForDist(
            () -> ProxyClient::new,
            () -> ProxyCommon::new
    );

    public static ProxyRender render = DistExecutor.safeRunForDist(
            () -> ProxyRenderClient::new,
            () -> ProxyRender::new
    );

    private Proxies() {
    }
}
