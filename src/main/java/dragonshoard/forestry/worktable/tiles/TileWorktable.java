
package dragonshoard.forestry.worktable.tiles;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.List;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import dragonshoard.core.util.CoreInventoryUtil;
import dragonshoard.core.util.CoreItemStackUtil;
import dragonshoard.forestry.core.inventory.InventoryAdapterTile;
import dragonshoard.forestry.core.inventory.InventoryGhostCrafting;
import dragonshoard.forestry.core.inventory.wrappers.InventoryMapper;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.recipes.RecipeUtil;
import dragonshoard.forestry.core.tiles.TileBase;
import dragonshoard.forestry.core.utils.InventoryUtil;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.registration.MenuRegistry;
import dragonshoard.forestry.worktable.gui.ContainerWorktable;
import dragonshoard.forestry.worktable.gui.GuiWorktable;
import dragonshoard.forestry.worktable.inventory.InventoryCraftingForestry;
import dragonshoard.forestry.worktable.inventory.InventoryWorktable;
import dragonshoard.forestry.worktable.recipes.MemorizedRecipe;
import dragonshoard.forestry.worktable.recipes.RecipeMemory;

public class TileWorktable extends TileBase implements ICrafterWorktable {

    private RecipeMemory recipeMemory = new RecipeMemory();
    private final InventoryAdapterTile<?> craftingDisplay;
    @Nullable
    private MemorizedRecipe currentRecipe;

    public TileWorktable(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {
        super(type, pos, state);

        setInternalInventory(new InventoryWorktable(this));
        craftingDisplay = new InventoryGhostCrafting<TileWorktable>(this, 10);
    }

    /* Loading and saving */

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        craftingDisplay.writeToNBT(tag);
        recipeMemory.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        craftingDisplay.readFromNBT(tag);
        recipeMemory = new RecipeMemory(tag);
    }

    /* Network synchronization */

    @Override
    public void writeData(PacketBufferForestry data) {
        super.writeData(data);
        craftingDisplay.writeData(data);
        recipeMemory.writeData(data);
    }

    @Override
    public void readData(PacketBufferForestry data) {
        super.readData(data);

        try {
            craftingDisplay.readData(data);
            recipeMemory.readData(data);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to read worktable data",
                    e
            );
        }
    }

    /* Recipe conflicts */

    public boolean hasRecipeConflict() {
        return currentRecipe != null && currentRecipe.hasRecipeConflict();
    }

    public void chooseNextConflictRecipe() {
        if (currentRecipe != null) {
            currentRecipe.incrementRecipe();
        }
    }

    public void choosePreviousConflictRecipe() {
        if (currentRecipe != null) {
            currentRecipe.decrementRecipe();
        }
    }

    @Override
    public ItemStack getResult(CraftingContainer inventoryCrafting, Level level) {
        if (inventoryCrafting instanceof InventoryCraftingForestry forestryCrafting
                && currentRecipe != null) {
            return currentRecipe.getCraftingResult(forestryCrafting, level);
        }

        return ItemStack.EMPTY;
    }

    /* ICrafterWorktable */

    @Override
    public boolean canTakeStack(int craftingSlotIndex) {
        return craftingSlotIndex != InventoryGhostCrafting.SLOT_CRAFTING_RESULT
                || canCraftCurrentRecipe();
    }

    private boolean canCraftCurrentRecipe() {
        return craftRecipe(true);
    }

    @Override
    public boolean onCraftingStart(Player player) {
        return craftRecipe(false);
    }

    private boolean craftRecipe(boolean simulate) {
        Level level = getLevel();

        if (currentRecipe == null || level == null) {
            return false;
        }

        Recipe<?> selectedRecipe = currentRecipe.getSelectedRecipe();
        if (!(selectedRecipe instanceof CraftingRecipe craftingRecipe)) {
            return false;
        }

        NonNullList<ItemStack> inventoryStacks = CoreInventoryUtil.getStacks(this);

        InventoryCraftingForestry crafting = RecipeUtil.getCraftRecipe(
                currentRecipe.getCraftMatrix(),
                inventoryStacks,
                level,
                craftingRecipe);

        if (crafting == null) {
            return false;
        }

        NonNullList<ItemStack> recipeItems = CoreInventoryUtil.getStacks(crafting);

        Container inventory;
        if (simulate) {
            SimpleContainer copy = new SimpleContainer(getContainerSize());
            CoreInventoryUtil.deepCopyInventoryContents(this, copy);
            inventory = copy;
        } else {
            inventory = this;
        }

        if (!InventoryUtil.deleteExactSet(inventory, recipeItems)) {
            return false;
        }

        if (!simulate) {
            // Show the ingredients that were actually consumed.
            currentRecipe.setCraftMatrix(crafting);
            setCurrentRecipe(currentRecipe);
            setChanged();
        }

        return true;
    }

    @Override
    public void onCraftingComplete(Player player) {
        Preconditions.checkNotNull(currentRecipe);

        Recipe<?> selectedRecipe = Preconditions.checkNotNull(
                currentRecipe.getSelectedRecipe());

        Level level = getLevel();
        if (level == null) {
            return;
        }

        InventoryCraftingForestry craftMatrix = currentRecipe.getCraftMatrix();

        NonNullList<ItemStack> remainingItems =
                getRemainingItems(selectedRecipe, craftMatrix);

        for (ItemStack remainingItem : remainingItems) {
            if (remainingItem.isEmpty()) {
                continue;
            }

            if (!CoreInventoryUtil.tryAddStack(this, remainingItem, true)) {
                player.drop(remainingItem, false);
            }
        }

        if (!level.isClientSide) {
            recipeMemory.memorizeRecipe(level.getGameTime(), currentRecipe);
        }

        setChanged();
    }

    @Nullable
    @Override
    public Recipe<?> getRecipeUsed() {
        return currentRecipe == null
                ? null
                : currentRecipe.getSelectedRecipe();
    }

    /* Recipe memory */

    public RecipeMemory getMemory() {
        return recipeMemory;
    }

    public void chooseRecipeMemory(int recipeIndex) {
        setCurrentRecipe(recipeMemory.getRecipe(recipeIndex));
    }

    private void setCraftingDisplay(Container craftMatrix) {
        for (int slot = 0; slot < craftMatrix.getContainerSize(); slot++) {
            craftingDisplay.setItem(slot, craftMatrix.getItem(slot).copy());
        }

        craftingDisplay.setChanged();
    }

    public Container getCraftingDisplay() {
        return new InventoryMapper(
                craftingDisplay,
                InventoryGhostCrafting.SLOT_CRAFTING_1,
                InventoryGhostCrafting.SLOT_CRAFTING_COUNT);
    }

    /**
     * Returns the full crafting display, including its result slot.
     */
    public Container getCraftingDisplayInventory() {
        return craftingDisplay;
    }

    public void clearCraftMatrix() {
        for (int slot = 0; slot < craftingDisplay.getContainerSize(); slot++) {
            craftingDisplay.setItem(slot, ItemStack.EMPTY);
        }

        currentRecipe = null;
        craftingDisplay.setChanged();
        setChanged();
    }

    public void setCurrentRecipe(InventoryCraftingForestry crafting) {
        Level level = getLevel();

        if (level == null) {
            return;
        }

        List<? extends Recipe<?>> recipes =
                RecipeUtil.findMatchingRecipes(crafting, level);

        MemorizedRecipe recipe = recipes.isEmpty()
                ? null
                : new MemorizedRecipe(crafting, recipes);

        if (currentRecipe != null && recipe != null
                && recipe.hasRecipe(currentRecipe.getSelectedRecipe())) {
            NonNullList<ItemStack> stacks = CoreInventoryUtil.getStacks(crafting);
            NonNullList<ItemStack> currentStacks =
            		CoreInventoryUtil.getStacks(currentRecipe.getCraftMatrix());

            if (CoreItemStackUtil.equalSets(stacks, currentStacks)) {
                return;
            }
        }

        setCurrentRecipe(recipe);
    }

    @Nullable
    public MemorizedRecipe getCurrentRecipe() {
        return currentRecipe;
    }

    public void setCurrentRecipe(@Nullable MemorizedRecipe recipe) {
        currentRecipe = recipe;

        if (recipe != null) {
            setCraftingDisplay(recipe.getCraftMatrix());
        } else {
            clearCraftingDisplayOnly();
        }

        setChanged();
    }

    private void clearCraftingDisplayOnly() {
        for (int slot = 0; slot < InventoryGhostCrafting.SLOT_CRAFTING_COUNT; slot++) {
            craftingDisplay.setItem(
                    InventoryGhostCrafting.SLOT_CRAFTING_1 + slot,
                    ItemStack.EMPTY);
        }

        craftingDisplay.setChanged();
    }

    /* GUI and container */


    @Override
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        return new GuiWorktable(
                (ContainerWorktable) getContainer(player, data),
                player.getInventory(),
                Component.translatable(
                        getBlockState().getBlock().getDescriptionId()
                ),
                this
        );
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerWorktable(
                MenuRegistry.WORKTABLE.get(),
                data,
                player,
                this
        );
    }

    @Override
    public BlockPos getCoordinates() {
        return getBlockPos();
    }
    
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static NonNullList<ItemStack> getRemainingItems(
            Recipe<?> recipe,
            CraftingContainer inventory
    ) {
        return ((Recipe) recipe).getRemainingItems(inventory);
    }
    
}
