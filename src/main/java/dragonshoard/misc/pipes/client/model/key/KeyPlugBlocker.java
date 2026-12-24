package dragonshoard.misc.pipes.client.model.key;

import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;

import dragonshoard.api.transport.pluggable.PluggableModelKey;

public final class KeyPlugBlocker extends PluggableModelKey {
    public KeyPlugBlocker(EnumFacing side) {
        super(BlockRenderLayer.CUTOUT, side);
    }

    /** Factory for {@link #KeyPlugBlocker(EnumFacing)} that avoids class verification errors. */
    public static PluggableModelKey create(EnumFacing side) {
        return new KeyPlugBlocker(side);
    }
}
