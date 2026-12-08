
package dragonshoard.forestry.decor.multifence;

import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.RecipeRegistration;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class MultiFenceRecipeEmbedded extends CustomRecipe {

    public MultiFenceRecipeEmbedded(
            ResourceLocation id,
            CraftingBookCategory category
    ) {
        super(id, category);
    }

    private ItemStack createResult(CraftingContainer crafting) {
        if (crafting.getContainerSize() < 9) {
            return ItemStack.EMPTY;
        }

        for (int row = 0; row < 3; row++) {
            ItemStack first = crafting.getItem(row * 3);
            ItemStack middle = crafting.getItem(row * 3 + 1);
            ItemStack last = crafting.getItem(row * 3 + 2);

            if (first.isEmpty() || middle.isEmpty() || last.isEmpty()) {
                continue;
            }

            // Both ends must be MultiFence items.
            if (!first.is(BlockRegistration.MULTIFENCE.get().asItem())
                    || !last.is(BlockRegistration.MULTIFENCE.get().asItem())) {
                continue;
            }

            FenceType firstType = MultiFenceManager.getFenceType(first);
            FenceType lastType = MultiFenceManager.getFenceType(last);

            if (firstType == null
                    || !firstType.equals(lastType)
                    || firstType.isEmbossed()) {
                continue;
            }

            FenceDescription description =
                    MultiFenceManager.getDescription(first);

            if (description == null) {
                continue;
            }

            MultiFenceManager.getPlankMaterial(middle);

            if (MultiFenceManager.getPlankMaterial(middle)
                    != description.getPrimaryMaterial()) {
                continue;
            }

            FenceType embossedType = new FenceType(
                    firstType.getSize(),
                    firstType.isSolid(),
                    true
            );

            return MultiFenceManager.createFence(
                    description.getPrimaryMaterial(),
                    description.getSecondaryMaterial(),
                    embossedType,
                    2
            );
        }

        return ItemStack.EMPTY;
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
        return RecipeRegistration.MULTIFENCE_EMBEDDED.get();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(
            CraftingContainer crafting
    ) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(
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
