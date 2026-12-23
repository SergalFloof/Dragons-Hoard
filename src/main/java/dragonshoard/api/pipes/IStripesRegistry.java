package dragonshoard.api.pipes;

import dragonshoard.api.core.EnumHandlerPriority;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface IStripesRegistry {

    default void addHandler(IStripesHandlerItem handler) {
        addHandler(handler, EnumHandlerPriority.NORMAL);
    }

    void addHandler(
            IStripesHandlerItem handler,
            EnumHandlerPriority priority
    );

    default void addHandler(IStripesHandlerBlock handler) {
        addHandler(handler, EnumHandlerPriority.NORMAL);
    }

    void addHandler(
            IStripesHandlerBlock handler,
            EnumHandlerPriority priority
    );

    boolean handleItem(
            Level level,
            BlockPos blockPos,
            Direction direction,
            ItemStack itemStack,
            Player player,
            IStripesActivator activator
    );

    boolean handleBlock(
            Level level,
            BlockPos blockPos,
            Direction direction,
            Player player,
            IStripesActivator activator
    );
}