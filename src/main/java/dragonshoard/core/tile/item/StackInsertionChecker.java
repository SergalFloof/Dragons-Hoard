package dragonshoard.core.tile.item;

import javax.annotation.Nonnull;
import net.minecraft.world.item.ItemStack;

@FunctionalInterface
public interface StackInsertionChecker {
    boolean canSet(int slot, @Nonnull ItemStack stack);
}