
package dragonshoard.forestry.decor.multifence;

import javax.annotation.Nullable;

import dragonshoard.forestry.design.carpentry.CarpentryWoodMaterial;

import net.minecraft.world.item.ItemStack;

public final class MultiFenceManager {

    private MultiFenceManager() {
    }

    @Nullable
    public static FenceDescription getDescription(final int metadata) {
        return FenceDescription.fromMetadata(metadata);
    }

    @Nullable
    public static FenceDescription getDescription(final ItemStack stack) {
        return getDescription(
                dragonshoard.forestry.core.blocks.TileEntityMetadata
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
