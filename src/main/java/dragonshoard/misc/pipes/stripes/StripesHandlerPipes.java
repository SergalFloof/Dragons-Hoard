
package dragonshoard.misc.pipes.stripes;

import dragonshoard.api.pipes.IStripesActivator;
import dragonshoard.api.pipes.IStripesHandlerItem;
import dragonshoard.api.pipes.core.IItemPipe;
import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.core.PipeDefinition;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class StripesHandlerPipes implements IStripesHandlerItem {

    @Override
    public boolean handle(
            Level level,
            BlockPos pos,
            Direction direction,
            ItemStack stack,
            Player player,
            IStripesActivator activator
    ) {
        if (!(stack.getItem() instanceof IItemPipe pipeItem)) {
            return false;
        }

        PipeDefinition pipeDefinition = pipeItem.getDefinition();

        if (pipeDefinition.flowType == PipeApi.flowItems) {
            // Item pipe: request extension at the end of the tick.
            if (PipeApi.extensionManager.requestPipeExtension(
                    level,
                    pos,
                    direction,
                    activator,
                    stack.copy()
            )) {
                // The extension manager handles the item later.
                player.getInventory().clearContent();
                return true;
            }
        }

        return false;
    }
}
