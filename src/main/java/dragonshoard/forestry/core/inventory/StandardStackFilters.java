package dragonshoard.forestry.core.inventory;

import java.util.function.Predicate;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.common.ForgeHooks;

/**
 * This interface is used with several of the functions in IItemTransfer to
 * provide a convenient means of dealing with entire classes of items without
 * having to specify each item individually.
 *
 */
public enum StandardStackFilters implements Predicate<ItemStack> {

    ALL {
        @Override
        public boolean test(ItemStack stack) {
            return true;
        }
    },
    FUEL {
        @Override
        public boolean test(ItemStack stack) {
            return ForgeHooks.getBurnTime(stack, RecipeType.SMELTING) > 0;
        }
    },
    FEED {
        @Override
        public boolean test(ItemStack stack) {
            return stack.isEdible()
                    || stack.is(Items.WHEAT)
                    || stack.is(ItemTags.VILLAGER_PLANTABLE_SEEDS);
        }
    }
}
