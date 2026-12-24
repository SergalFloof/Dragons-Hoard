
package dragonshoard.core.debug;

import dragonshoard.core.client.render.DetachedRenderer;

public interface IAdvDebugTarget {

    void disableDebugging();

    boolean doesExistInWorld();

    void sendDebugState();

    DetachedRenderer.IDetachedRenderer getDebugRenderer();
}
