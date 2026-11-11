
package dragonshoard.forestry.core.tiles;

import net.minecraft.core.BlockPos;

/**
 * Networked tile entities that have a client-side active flag.
 */
public interface IActivatable {

    BlockPos getCoordinates();

    boolean isActive();

    void setActive(boolean active);
}
