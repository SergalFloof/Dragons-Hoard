
package dragonshoard.arboretum.core.gui;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.gui.minecraft.Window;

public interface IGUID {

    int ordinal();

    @Nullable
    Window getWindow(
            Player player,
            Level world,
            int x,
            int y,
            int z,
            Dist side
    );
}
