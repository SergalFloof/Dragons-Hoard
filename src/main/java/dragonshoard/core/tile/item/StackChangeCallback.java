package dragonshoard.core.tile.item;

import javax.annotation.Nonnull;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;

@FunctionalInterface
public interface StackChangeCallback {
    void onStackChange(
            IItemHandlerModifiable handler,
            int slot,
            @Nonnull ItemStack before,
            @Nonnull ItemStack after
    );
}