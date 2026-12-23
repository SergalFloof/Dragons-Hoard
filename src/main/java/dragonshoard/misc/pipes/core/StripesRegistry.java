
package dragonshoard.misc.pipes.core;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import dragonshoard.api.core.EnumHandlerPriority;
import dragonshoard.api.pipes.IStripesActivator;
import dragonshoard.api.pipes.IStripesHandlerBlock;
import dragonshoard.api.pipes.IStripesHandlerItem;
import dragonshoard.api.pipes.IStripesRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public enum StripesRegistry implements IStripesRegistry {
    INSTANCE;

    private final EnumMap<EnumHandlerPriority, List<IStripesHandlerItem>> itemHandlers =
            new EnumMap<>(EnumHandlerPriority.class);

    private final EnumMap<EnumHandlerPriority, List<IStripesHandlerBlock>> blockHandlers =
            new EnumMap<>(EnumHandlerPriority.class);

    StripesRegistry() {
        for (EnumHandlerPriority priority : EnumHandlerPriority.VALUES) {
            itemHandlers.put(priority, new ArrayList<>());
            blockHandlers.put(priority, new ArrayList<>());
        }
    }

    @Override
    public void addHandler(IStripesHandlerItem handler, EnumHandlerPriority priority) {
        itemHandlers.get(priority).add(handler);
    }

    @Override
    public void addHandler(IStripesHandlerBlock handler, EnumHandlerPriority priority) {
        blockHandlers.get(priority).add(handler);
    }

    @Override
    public boolean handleItem(
            Level level,
            BlockPos pos,
            Direction direction,
            ItemStack stack,
            Player player,
            IStripesActivator activator
    ) {
        for (EnumHandlerPriority priority : EnumHandlerPriority.VALUES) {
            for (IStripesHandlerItem handler : itemHandlers.get(priority)) {
                if (handler.handle(level, pos, direction, stack, player, activator)) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean handleBlock(
            Level level,
            BlockPos pos,
            Direction direction,
            Player player,
            IStripesActivator activator
    ) {
        for (EnumHandlerPriority priority : EnumHandlerPriority.VALUES) {
            for (IStripesHandlerBlock handler : blockHandlers.get(priority)) {
                if (handler.handle(level, pos, direction, player, activator)) {
                    return true;
                }
            }
        }

        return false;
    }
}
