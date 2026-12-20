
package dragonshoard.arboretum.apiculture.inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.annotation.Nullable;

import org.apache.commons.lang3.tuple.Pair;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class AlvearyMutationHandler {

    private static final int MUTATIONS_CAPACITY = 10;

    private static final List<Pair<ItemStack, Float>> MUTATIONS =
            new ArrayList<>(MUTATIONS_CAPACITY);

    public static boolean isMutationItem(ItemStack item) {
        return getMutationMult(item) > 1.0F;
    }

    public static float getMutationMult(ItemStack item) {
        if (!item.isEmpty()) {
            for (final Pair<ItemStack, Float> mutation : MUTATIONS) {
                ItemStack key = mutation.getKey();

                if (ItemStack.isSameItemSameTags(item, key)) {
                    return mutation.getValue();
                }
            }
        }

        return 1.0F;
    }

    public static void addMutationItem(
            @Nullable Item item,
            float chance
    ) {
        if (item != null) {
            addMutationItem(new ItemStack(item), chance);
        }
    }

    public static void addMutationItem(
            ItemStack item,
            float chance
    ) {
        if (item.isEmpty()) {
            return;
        }

        MUTATIONS.add(Pair.of(item, chance));
        MUTATIONS.sort(Comparator.comparing(Pair::getValue));
    }

    public static void registerMutationItems() {
        addMutationItem(new ItemStack(Blocks.SOUL_SAND), 1.5F);
        addMutationItem(new ItemStack(Items.ENDER_PEARL), 2.0F);
        addMutationItem(new ItemStack(Items.ENDER_EYE), 4.0F);
    }

    public static List<Pair<ItemStack, Float>> getMutagens() {
        return Collections.unmodifiableList(MUTATIONS);
    }
}
