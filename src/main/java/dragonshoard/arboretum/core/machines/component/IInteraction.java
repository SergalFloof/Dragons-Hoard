package dragonshoard.arboretum.core.machines.component;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface IInteraction {

    interface ChunkUnload {
        void onChunkUnload();
    }

    interface Invalidation {
        void onInvalidation();
    }

    interface RightClick {

        void onRightClick(
                Level world,
                BlockPos pos,
                BlockState state,
                Player player,
                InteractionHand hand,
                Direction facing,
                float hitX,
                float hitY,
                float hitZ
        );
    }
}