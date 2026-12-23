package dragonshoard.api.pipes.pluggable;

import java.util.Objects;

import net.minecraft.core.Direction;
import net.minecraft.client.renderer.RenderType;

public abstract class PluggableModelKey {

    public final RenderType layer;
    public final Direction side;

    private final int hash;

    public PluggableModelKey(RenderType layer, Direction side) {
        if (layer != RenderType.cutout() && layer != RenderType.translucent()) {
            throw new IllegalArgumentException(
                    "Can only use CUTOUT or TRANSLUCENT at the moment (was " + layer + ")"
            );
        }

        if (side == null) {
            throw new NullPointerException("side");
        }

        this.layer = layer;
        this.side = side;
        this.hash = Objects.hash(layer, side);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        PluggableModelKey other = (PluggableModelKey) obj;

        return layer == other.layer && side == other.side;
    }

    @Override
    public int hashCode() {
        return hash;
    }
}