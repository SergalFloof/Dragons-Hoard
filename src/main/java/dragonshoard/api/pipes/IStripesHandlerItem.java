package dragonshoard.api.pipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface IStripesHandlerItem {

    boolean handle(
            Level level,
            BlockPos blockPos,
            Direction direction,
            ItemStack itemStack,
            Player player,
            IStripesActivator activator
    );
}