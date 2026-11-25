
package dragonshoard.forestry.core.proxy;

import dragonshoard.forestry.core.gui.IGUID;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

public interface IModProxy extends IProxyCore {

    void openGui(
            IGUID id,
            Player player,
            BlockPos pos
    );
}
