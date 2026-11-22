
package dragonshoard.forestry.core.gui;

import dragonshoard.forestry.core.gui.minecraft.Window;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

public interface IBinnieGUID {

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
