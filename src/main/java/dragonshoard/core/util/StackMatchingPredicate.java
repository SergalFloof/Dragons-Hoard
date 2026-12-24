package dragonshoard.core.util;

import javax.annotation.Nonnull;

import net.minecraft.world.item.ItemStack;

@FunctionalInterface
public interface StackMatchingPredicate {

    boolean isMatching(@Nonnull ItemStack stack1, @Nonnull ItemStack stack2);
}