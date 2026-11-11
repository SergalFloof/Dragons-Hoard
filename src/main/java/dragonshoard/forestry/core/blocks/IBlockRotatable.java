
package dragonshoard.forestry.core.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public interface IBlockRotatable {

    void rotateAfterPlacement(
            Player player,
            Level level,
            BlockPos pos,
            Direction side
    );
}
