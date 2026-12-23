package dragonshoard.api.pipes;

import javax.annotation.Nonnull;

import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

public interface IInjectable {

    boolean canInjectItems(Direction direction);

    @Nonnull
    ItemStack injectItem(
            @Nonnull ItemStack itemStack,
            boolean doAdd,
            Direction direction,
            DyeColor color,
            double speed
    );
}