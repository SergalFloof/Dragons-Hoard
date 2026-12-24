
package dragonshoard.misc.facades.client.model.key;

import dragonshoard.api.transport.pluggable.PluggableModelKey;

import java.util.Objects;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class KeyPlugFacade extends PluggableModelKey {

    public final BlockState state;
    public final boolean isHollow;

    private final int hash;

    public KeyPlugFacade(RenderType layer, Direction side, BlockState state, boolean isHollow) {
        super(layer, side);

        this.state = Objects.requireNonNull(state, "state");
        this.isHollow = isHollow;
        this.hash = Objects.hash(layer, side, state, isHollow);
    }

    @Override
    public int hashCode() {
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }

        if (obj == null || obj.getClass() != getClass()) {
            return false;
        }

        KeyPlugFacade other = (KeyPlugFacade) obj;

        return other.isHollow == isHollow
                && other.layer == layer
                && other.state == state
                && other.side == side;
    }
}
