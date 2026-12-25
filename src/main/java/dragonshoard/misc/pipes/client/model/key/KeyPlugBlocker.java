
package dragonshoard.misc.pipes.client.model.key;

import dragonshoard.api.pipes.pluggable.PluggableModelKey;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;

public final class KeyPlugBlocker extends PluggableModelKey {

    public KeyPlugBlocker(Direction side) {
        super(RenderType.cutout(), side);
    }

    public static PluggableModelKey create(Direction side) {
        return new KeyPlugBlocker(side);
    }
}
