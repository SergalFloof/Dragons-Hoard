package dragonshoard.forestry.botany.recipes;

import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.registration.RecipeRegistration;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/**
 * Makes four stained-glass blocks from four glass blocks and a colored pigment.
 * The custom recipe is necessary because ordinary Ingredient matching ignores
 * the pigment item's legacy damage-based color variant.
 */
public class StainedGlassRecipe extends CustomRecipe {

    public StainedGlassRecipe(
            ResourceLocation id,
            CraftingBookCategory category
    ) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer crafting, Level level) {
        if (crafting.getWidth() != 3 || crafting.getHeight() != 3) {
            return false;
        }

        int[] glassSlots = {1, 3, 5, 7};
        int pigmentSlot = 4;

        for (int slot = 0; slot < crafting.getContainerSize(); slot++) {
            ItemStack stack = crafting.getItem(slot);

            if (slot == pigmentSlot) {
                if (stack.isEmpty()
                        || stack.getItem() != ItemRegistration.BOTANY_PIGMENT.get()) {
                    return false;
                }
            } else if (contains(glassSlots, slot)) {
                if (!stack.is(Blocks.GLASS)) {
                    return false;
                }
            } else if (!stack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack assemble(
            CraftingContainer crafting,
            RegistryAccess registries
    ) {
        ItemStack pigment = crafting.getItem(4);

        if (pigment.isEmpty()
                || pigment.getItem() != ItemRegistration.BOTANY_PIGMENT.get()) {
            return ItemStack.EMPTY;
        }

        ItemStack result = TileEntityMetadata.getItemStack(
                BlockRegistration.BOTANY_STAINED_GLASS.get(),
                pigment.getDamageValue()
        );
        result.setCount(4);
        return result;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer crafting) {
        return NonNullList.withSize(
                crafting.getContainerSize(),
                ItemStack.EMPTY
        );
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistration.BOTANY_STAINED_GLASS.get();
    }

    private static boolean contains(int[] values, int target) {
        for (int value : values) {
            if (value == target) {
                return true;
            }
        }
        return false;
    }
}
