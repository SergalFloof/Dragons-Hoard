package dragonshoard.api.pipes;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dragonshoard.api.pipes.core.IPipeHolder;
import dragonshoard.api.pipes.pluggable.PipePluggable;

import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface IItemPluggable {

    @Nullable
    PipePluggable onPlace(
            @Nonnull ItemStack itemStack,
            IPipeHolder pipeHolder,
            Direction direction,
            Player player,
            InteractionHand hand
    );
}