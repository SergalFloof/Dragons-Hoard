
package dragonshoard.forestry.core.capabilities;

import dragonshoard.forestry.core.tiles.TilePowered;

public class HasWorkWrapper {

    private final TilePowered self;

    public HasWorkWrapper(TilePowered self) {
        this.self = self;
    }

    public boolean hasWork() {
        return self.hasWork();
    }
}
