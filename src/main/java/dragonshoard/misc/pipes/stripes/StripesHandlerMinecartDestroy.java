
package dragonshoard.misc.pipes.stripes;

import java.util.Collections;
import java.util.List;

import dragonshoard.api.pipes.IStripesActivator;
import dragonshoard.api.pipes.IStripesHandlerBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public enum StripesHandlerMinecartDestroy implements IStripesHandlerBlock {
    INSTANCE;

    @Override
    public boolean handle(
            Level level,
            BlockPos pos,
            Direction direction,
            Player player,
            IStripesActivator activator
    ) {
        AABB box = new AABB(pos);

        List<AbstractMinecart> minecarts = level.getEntitiesOfClass(
                AbstractMinecart.class,
                box
        );

        if (minecarts.isEmpty()) {
            return false;
        }

        Collections.shuffle(minecarts);

        AbstractMinecart cart = minecarts.get(0);

        if (cart instanceof AbstractMinecartContainer container) {
            for (int i = 0; i < container.getContainerSize(); i++) {
                ItemStack stack = container.getItem(i);

                if (stack.isEmpty()) {
                    continue;
                }

                ItemStack removed = stack.copy();
                container.setItem(i, ItemStack.EMPTY);

                // Safety check: only transfer items that were actually removed.
                if (container.getItem(i).isEmpty()) {
                    activator.sendItem(removed, direction);
                }
            }
        }

        ItemStack cartItem = cart.getPickResult();

        cart.discard();

        if (!cartItem.isEmpty()) {
            activator.sendItem(cartItem, direction);
        }

        return true;
    }
}
