package dragonshoard.arboretum.core.items;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemOverlay extends ItemForestry implements IColoredItem {

    private static final String OVERLAY_TAG = "ForestryOverlay";

    public interface IOverlayInfo {
        String getUid();

        int getPrimaryColor();

        int getSecondaryColor();

        boolean isSecret();
    }

    protected final IOverlayInfo[] overlays;

    public ItemOverlay(IOverlayInfo[] overlays) {
        this(new Item.Properties(), overlays);
    }

    public ItemOverlay(Item.Properties properties, IOverlayInfo[] overlays) {
        super(properties);
        this.overlays = overlays;
    }

    /**
     * Creates an item stack using an overlay index stored in NBT.
     */
    protected ItemStack createOverlayStack(int index, int amount) {
        if (index < 0 || index >= overlays.length) {
            throw new IllegalArgumentException("Invalid overlay index: " + index);
        }

        ItemStack stack = new ItemStack(this, amount);
        stack.getOrCreateTag().putInt(OVERLAY_TAG, index);
        return stack;
    }

    /**
     * Adds each non-secret overlay variant to a creative inventory collection.
     */
    public void addCreativeItems(List<ItemStack> subItems, boolean hideSecrets) {
        for (int i = 0; i < overlays.length; i++) {
            if (!hideSecrets || !overlays[i].isSecret()) {
                subItems.add(createOverlayStack(i, 1));
            }
        }
    }

    /**
     * Gets the overlay index stored in an item stack.
     */
    protected int getOverlayIndex(ItemStack stack) {
        if (!stack.hasTag()) {
            return 0;
        }

        int index = stack.getTag().getInt(OVERLAY_TAG);

        if (index < 0 || index >= overlays.length) {
            return 0;
        }

        return index;
    }

    /**
     * Gets the overlay information associated with an item stack.
     */
    protected IOverlayInfo getOverlayInfo(ItemStack stack) {
        return overlays[getOverlayIndex(stack)];
    }

    /**
     * Stable JEI subtype identifier for this overlay variant.
     */
    public String getSubtypeUid(ItemStack stack) {
        return getOverlayInfo(stack).getUid();
    }

    /**
     * Gets the translated name for the selected overlay.
     */
    @Override
    public Component getName(ItemStack stack) {
        int index = getOverlayIndex(stack);
        String translationKey = getDescriptionId() + "." + overlays[index].getUid();

        return Component.translatable(translationKey);
    }

    /**
     * Gets the tint color for the selected overlay.
     */
    @Override
    public int getColorFromItemstack(ItemStack stack, int tintIndex) {
        IOverlayInfo overlayInfo = getOverlayInfo(stack);

        if (tintIndex == 0 || overlayInfo.getSecondaryColor() == 0) {
            return overlayInfo.getPrimaryColor();
        }

        return overlayInfo.getSecondaryColor();
    }
}
