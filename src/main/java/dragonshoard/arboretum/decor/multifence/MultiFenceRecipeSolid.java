
package dragonshoard.arboretum.decor.multifence;

import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.arboretum.registration.RecipeRegistration;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.level.Level;

public class MultiFenceRecipeSolid extends CustomRecipe {

    public MultiFenceRecipeSolid(
            ResourceLocation id,
            CraftingBookCategory category
    ) {
        super(id, category);
    }

    private ItemStack createResult(CraftingContainer crafting) {
        if (crafting.getContainerSize() != 9) {
            return ItemStack.EMPTY;
        }

        for (int row = 0; row < 3; row++) {
            ItemStack first = crafting.getItem(row * 3);
            ItemStack second = crafting.getItem(row * 3 + 1);
            ItemStack third = crafting.getItem(row * 3 + 2);

            if (!isMultiFence(first)
                    || !isMultiFence(second)
                    || !isMultiFence(third)) {
                continue;
            }

            FenceType type = MultiFenceManager.getFenceType(first);
            FenceType secondType = MultiFenceManager.getFenceType(second);
            FenceType thirdType = MultiFenceManager.getFenceType(third);

            if (type == null
                    || !type.equals(secondType)
                    || !type.equals(thirdType)
                    || type.isSolid()) {
                continue;
            }

            FenceDescription description =
                    MultiFenceManager.getDescription(first);

            if (description == null) {
                continue;
            }

            FenceType solidType = new FenceType(
                    type.getSize(),
                    true,
                    type.isEmbossed()
            );

            return MultiFenceManager.createFence(
                    description.getPrimaryMaterial(),
                    description.getSecondaryMaterial(),
                    solidType,
                    2
            );
        }

        return ItemStack.EMPTY;
    }

    private boolean isMultiFence(ItemStack stack) {
        return !stack.isEmpty()
                && stack.is(BlockRegistration.MULTIFENCE.get().asItem());
    }

    @Override
    public boolean matches(CraftingContainer crafting, Level level) {
        return !createResult(crafting).isEmpty();
    }

    @Override
    public ItemStack assemble(
            CraftingContainer crafting,
            RegistryAccess registryAccess
    ) {
        return createResult(crafting).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistration.MULTIFENCE_SOLID.get();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(
            CraftingContainer crafting
    ) {
        NonNullList<ItemStack> remaining =
                NonNullList.withSize(
                        crafting.getContainerSize(),
                        ItemStack.EMPTY
                );

        for (int slot = 0; slot < crafting.getContainerSize(); slot++) {
            ItemStack stack = crafting.getItem(slot);

            if (!stack.isEmpty()) {
                remaining.set(
                        slot,
                        stack.getItem().getCraftingRemainingItem(stack)
                );
            }
        }

        return remaining;
    }
}
