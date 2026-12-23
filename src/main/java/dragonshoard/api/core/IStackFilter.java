package dragonshoard.api.core;

import javax.annotation.Nonnull;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

public interface IStackFilter {

    default IStackFilter and(IStackFilter filter) {
        IStackFilter before = this;
        return stack -> before.matches(stack) && filter.matches(stack);
    }

    default NonNullList<ItemStack> getExamples() {
        return NonNullList.withSize(0, ItemStack.EMPTY);
    }

    boolean matches(@Nonnull ItemStack itemStack);
}