
package dragonshoard.misc.pipes.stripes;

import java.util.Collections;
import java.util.List;

import dragonshoard.api.pipes.IStripesActivator;
import dragonshoard.api.pipes.IStripesHandlerItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public enum StripesHandlerEntityInteract implements IStripesHandlerItem {
    INSTANCE;

    @Override
    public boolean handle(
            Level level,
            BlockPos pos,
            Direction direction,
            ItemStack stack,
            Player player,
            IStripesActivator activator
    ) {
        if (level.isClientSide) {
            return false;
        }

        AABB bounds = new AABB(pos.relative(direction));

        List<LivingEntity> entities = level.getEntitiesOfClass(
                LivingEntity.class,
                bounds
        );

        Collections.shuffle(entities);

        for (LivingEntity entity : entities) {
            if (player.interactOn(entity, InteractionHand.MAIN_HAND)
                    == InteractionResult.SUCCESS) {
                return true;
            }
        }

        return false;
    }
}
