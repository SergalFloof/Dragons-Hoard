package dragonshoard.api.pipes;

import javax.annotation.Nonnull;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

public interface IStripesActivator {

    boolean sendItem(@Nonnull ItemStack itemStack, Direction direction);

    void dropItem(@Nonnull ItemStack itemStack, Direction direction);
}