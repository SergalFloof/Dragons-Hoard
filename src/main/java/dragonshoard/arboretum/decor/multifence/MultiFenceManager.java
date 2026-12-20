
package dragonshoard.arboretum.decor.multifence;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.blocks.TileEntityMetadata;
import dragonshoard.arboretum.design.carpentry.CarpentryWoodMaterial;
import dragonshoard.arboretum.registration.BlockRegistration;
import net.minecraft.world.item.ItemStack;

public final class MultiFenceManager {

    private MultiFenceManager() {
    }

    @Nullable
    public static FenceDescription getDescription(final int metadata) {
        return FenceDescription.fromMetadata(metadata);
    }
    
    public static ItemStack createFence(
            final CarpentryWoodMaterial primary,
            final CarpentryWoodMaterial secondary,
            final FenceType type,
            final int count
    ) {
        if (primary == null || secondary == null || type == null
                || !type.isValid()) {
            return ItemStack.EMPTY;
        }

        FenceDescription description =
                new FenceDescription(type, primary, secondary);

        ItemStack result = TileEntityMetadata.getItemStack(
                BlockRegistration.MULTIFENCE.get(),
                description.getMetadata()
        );

        result.setCount(count);
        return result;
    }

    @Nullable
    public static FenceDescription getDescription(final ItemStack stack) {
        return getDescription(
                dragonshoard.arboretum.core.blocks.TileEntityMetadata
                        .getItemDamage(stack)
        );
    }

    @Nullable
    public static FenceType getFenceType(final ItemStack stack) {
        FenceDescription description = getDescription(stack);

        return description == null
                ? null
                : description.getFenceType();
    }

    @Nullable
    public static CarpentryWoodMaterial getPlankMaterial(
            final ItemStack stack
    ) {
        if (stack.isEmpty()) {
            return null;
        }

        for (CarpentryWoodMaterial material :
                CarpentryWoodMaterial.values()) {

            ItemStack materialStack = material.getStack(false);

            if (!materialStack.isEmpty()
                    && ItemStack.isSameItem(materialStack, stack)) {
                return material;
            }
        }

        return null;
    }
}
