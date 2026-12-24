package dragonshoard.core.inventory.filter;

import javax.annotation.Nonnull;

import dragonshoard.api.core.IStackFilter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.common.ForgeHooks;

public enum StackFilter implements IStackFilter {

    ALL {
        @Override
        public boolean matches(@Nonnull ItemStack stack) {
            return true;
        }
    },

    FUEL {
        @Override
        public boolean matches(@Nonnull ItemStack stack) {
            return ForgeHooks.getBurnTime(stack, RecipeType.SMELTING) > 0;
        }
    };

    @Override
    public abstract boolean matches(@Nonnull ItemStack stack);
}