
package dragonshoard.binnie.core.gui;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

import dragonshoard.forestry.core.gui.IBinnieGUID;
import dragonshoard.forestry.core.gui.minecraft.Window;

public final class BinnieGUIHandler {

    private final IBinnieGUID[] guiIds;

    public BinnieGUIHandler(final IBinnieGUID[] guiIds) {
        this.guiIds = guiIds;
    }

    /**
     * Finds and creates the requested GUI window.
     *
     * @param id GUI ordinal
     * @param player Player opening the GUI
     * @param world World containing the GUI
     * @param x X coordinate
     * @param y Y coordinate
     * @param z Z coordinate
     * @param side Logical side creating the window
     * @return The requested window, or null if no matching GUI exists
     */
    @Nullable
    public Window getWindow(
            final int id,
            final Player player,
            final Level world,
            final int x,
            final int y,
            final int z,
            final Dist side
    ) {
        for (final IBinnieGUID guid : this.guiIds) {
            if (guid.ordinal() == id) {
                return guid.getWindow(
                        player,
                        world,
                        x,
                        y,
                        z,
                        side
                );
            }
        }

        return null;
    }
}
