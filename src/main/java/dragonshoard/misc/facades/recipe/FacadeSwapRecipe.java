package dragonshoard.misc.facades.recipe;

import dragonshoard.misc.facades.item.ItemPluggableFacade;
import dragonshoard.misc.facades.plug.FacadeInstance;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

public class FacadeSwapRecipe extends CustomRecipe {

	public static final RecipeSerializer<FacadeSwapRecipe> SERIALIZER =
		    new SimpleCraftingRecipeSerializer<>(FacadeSwapRecipe::new);

	public FacadeSwapRecipe(
		    ResourceLocation id,
		    CraftingBookCategory category
		) {
		    super(id, category);
		}

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        int found = 0;

        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);

            if (stack.isEmpty()) {
                continue;
            }

            if (!(stack.getItem() instanceof ItemPluggableFacade)) {
                return false;
            }

            found++;
        }

        return found == 1;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);

            if (stack.isEmpty()) {
                continue;
            }

            if (!(stack.getItem() instanceof ItemPluggableFacade facadeItem)) {
                return ItemStack.EMPTY;
            }

            FacadeInstance facade = ItemPluggableFacade.getStates(stack);

            if (facade == null) {
                return ItemStack.EMPTY;
            }

            return facadeItem.createItemStack(facade.withSwappedIsHollow());
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }
}
