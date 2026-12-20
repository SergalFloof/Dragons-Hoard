
package dragonshoard.arboretum.decor.multifence;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.design.carpentry.CarpentryWoodMaterial;
import dragonshoard.arboretum.registration.RecipeRegistration;

public class MultiFenceRecipeSize extends CustomRecipe {

    public MultiFenceRecipeSize(
            ResourceLocation id,
            CraftingBookCategory category
    ) {
        super(id, category);
    }

    private ItemStack createResult(CraftingContainer crafting) {
        if (crafting.getContainerSize() != 9) {
            return ItemStack.EMPTY;
        }

        StringBuilder recipePattern = new StringBuilder();
        List<CarpentryWoodMaterial> materials = new ArrayList<>();

        for (int slot = 0; slot < crafting.getContainerSize(); slot++) {
            ItemStack stack = crafting.getItem(slot);

            if (stack.isEmpty()) {
                recipePattern.append(' ');
                continue;
            }

            CarpentryWoodMaterial material =
                    MultiFenceManager.getPlankMaterial(stack);

            if (material == null) {
                return ItemStack.EMPTY;
            }

            if (!materials.contains(material)) {
                materials.add(material);

                if (materials.size() > 2) {
                    return ItemStack.EMPTY;
                }
            }

            recipePattern.append(materials.indexOf(material));
        }

        if (materials.isEmpty()) {
            return ItemStack.EMPTY;
        }

        for (MultiFenceRecipePattern pattern : MultiFenceRecipePattern.VALUES) {
            if (pattern.matches(recipePattern.toString())
                    && pattern.getTypeCount() <= materials.size()) {

                return pattern.createFence(
                        materials.get(0),
                        materials.get(pattern.getTypeCount() - 1)
                );
            }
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
        return RecipeRegistration.MULTIFENCE_SIZE.get();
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
