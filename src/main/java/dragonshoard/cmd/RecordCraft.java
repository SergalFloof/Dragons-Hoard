package dragonshoard.cmd;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class RecordCraft {

    private final int craftWidth;
    private final int craftHeight;
    private final CraftItem[][] items;
    private final ItemStack result;

    public static class CraftItem {

        private final Item item;
        private final boolean metadataNeeded;
        private final int metadata;

        /**
         * Creates an ingredient that matches the item regardless
         * of its legacy metadata value.
         */
        public CraftItem(Item item) {
            this.item = item;
            this.metadataNeeded = false;
            this.metadata = 0;
        }

        /**
         * Creates an ingredient that requires a specific legacy
         * metadata value.
         *
         * Note: Modern Minecraft items do not generally use metadata
         * in the same way as Minecraft 1.8.9.
         */
        public CraftItem(Item item, int metadata) {
            this.item = item;
            this.metadataNeeded = true;
            this.metadata = metadata;
        }

        public boolean matches(ItemStack stack) {
            if (stack.isEmpty()) {
                return false;
            }

            if (stack.getItem() != item) {
                return false;
            }

            // Legacy metadata support will be handled separately.
            return !metadataNeeded || stack.getDamageValue() == metadata;
        }
    }

    public RecordCraft(
            int craftWidth,
            int craftHeight,
            CraftItem[][] items,
            ItemStack result) {

        this.craftWidth = craftWidth;
        this.craftHeight = craftHeight;
        this.items = items;
        this.result = result.copy();
    }

    public ItemStack getResult() {
        return result.copy();
    }

    public boolean matches(
            int width,
            int height,
            ItemStack[][] ingredients) {

        if (width != craftWidth || height != craftHeight) {
            return false;
        }

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                CraftItem required = items[x][y];
                ItemStack provided = ingredients[x][y];

                if (required == null) {
                    if (!provided.isEmpty()) {
                        return false;
                    }
                } else if (!required.matches(provided)) {
                    return false;
                }
            }
        }

        return true;
    }
}