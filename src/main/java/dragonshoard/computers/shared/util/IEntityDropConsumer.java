package dragonshoard.computers.shared.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public interface IEntityDropConsumer
{
    void consumeDrop(Entity dropper, @Nonnull ItemStack drop);
}