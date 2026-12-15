
package dragonshoard.forestry.factory.recipes;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;

import dragonshoard.forestry.api.arboriculture.recipes.ILumbermillManager;
import dragonshoard.forestry.api.arboriculture.recipes.ILumbermillRecipe;
import dragonshoard.forestry.factory.machines.lumbermill.recipes.LumbermillRecipe;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.Collection;

public class LumbermillRecipeManager implements ILumbermillManager {

    private static final Multimap<Item, ILumbermillRecipe> recipes =
            ArrayListMultimap.create();

    private static final TransientCraftingContainer FAKE_CRAFT_INV =
            new FakeInventoryCrafting();

    public static ItemStack getPlankProduct(
            final ItemStack logStack,
            final Level world
    ) {
        if (logStack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        final Item logItem = logStack.getItem();

        for (final ILumbermillRecipe recipe : recipes.get(logItem)) {
            if (ItemStack.isSameItem(recipe.getInput(), logStack)) {
                return recipe.getOutput().copy();
            }
        }

        if (isLogItem(logStack)) {
            return getRecipeWithPlanksOutput(logStack.copy(), world);
        }

        return ItemStack.EMPTY;
    }

    /**
     * Identifies log and wood blocks by block class rather than relying on
     * the minecraft:logs item tag. Forestry logs extend RotatedPillarBlock.
     */
    public static boolean isLogItem(final ItemStack stack) {
        return !stack.isEmpty()
                && stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof RotatedPillarBlock;
    }
    public static ItemStack getRecipeWithPlanksOutput(
            final ItemStack logStack,
            @Nullable final Level world
    ) {
        if (world == null || logStack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        FAKE_CRAFT_INV.clearContent();
        FAKE_CRAFT_INV.setItem(0, logStack);

        final Collection<CraftingRecipe> craftingRecipes =
                world.getRecipeManager().getRecipesFor(
                        RecipeType.CRAFTING,
                        FAKE_CRAFT_INV,
                        world
                );

        for (final CraftingRecipe recipe : craftingRecipes) {
            try {
                if (recipe.matches(FAKE_CRAFT_INV, world)) {
                    final ItemStack recipeOutput =
                            recipe.assemble(
                                    FAKE_CRAFT_INV,
                                    world.registryAccess()
                            );

                    if (!recipeOutput.isEmpty()
                            && recipeOutput.is(ItemTags.PLANKS)) {
                        return recipeOutput;
                    }
                }
            } catch (RuntimeException | LinkageError ignored) {
                // Ignore recipes that cannot be evaluated by the fake inventory.
            }
        }

        return ItemStack.EMPTY;
    }

    @Override
    public void addRecipe(
            final ItemStack input,
            final ItemStack output
    ) {
        final Item item = input.getItem();

        recipes.put(
                item,
                new LumbermillRecipe(input, output)
        );
    }

    @Override
    public boolean addRecipe(final ILumbermillRecipe recipe) {
        final Item item = recipe.getInput().getItem();
        return recipes.put(item, recipe);
    }

    @Override
    public boolean removeRecipe(final ILumbermillRecipe recipe) {
        final Item item = recipe.getInput().getItem();
        return recipes.get(item).remove(recipe);
    }

    @Override
    public Collection<ILumbermillRecipe> recipes() {
        return recipes.values();
    }

    private static class FakeCraftingHandler extends AbstractContainerMenu {

        protected FakeCraftingHandler() {
            super(null, -1);
        }

        @Override
        public ItemStack quickMoveStack(
                final Player player,
                final int index
        ) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean stillValid(final Player player) {
            return false;
        }
    }

    private static class FakeInventoryCrafting extends TransientCraftingContainer {

        public FakeInventoryCrafting() {
            super(new FakeCraftingHandler(), 3, 3);
        }
    }
}
