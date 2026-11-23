
package dragonshoard.forestry.core.proxy;

import dragonshoard.forestry.core.gui.IBinnieGUID;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

public interface IModProxy extends IProxyCore {

    void openGui(
            IBinnieGUID id,
            Player player,
            BlockPos pos
    );
}
