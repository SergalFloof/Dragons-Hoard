package dragonshoard.api.pipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public interface IStripesHandlerBlock {

    boolean handle(
            Level level,
            BlockPos blockPos,
            Direction direction,
            Player player,
            IStripesActivator activator
    );
}