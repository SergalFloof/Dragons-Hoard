
package dragonshoard.forestry.worktable.recipes;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.RecipeHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.core.INbtReadable;
import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.core.network.IStreamable;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.utils.InventoryUtil;
import dragonshoard.forestry.worktable.inventory.InventoryCraftingForestry;

public final class MemorizedRecipe implements INbtWritable, INbtReadable, IStreamable {
    private InventoryCraftingForestry craftMatrix = new InventoryCraftingForestry();
    private final List<Recipe<?>> recipes = new ArrayList<>();
    private final List<ResourceLocation> recipeIds = new ArrayList<>();

    private int selectedRecipe;
    private long lastUsed;
    private boolean locked;

    public MemorizedRecipe(PacketBufferForestry data) throws IOException {
        readData(data);
    }

    public MemorizedRecipe(CompoundTag nbt) {
        readFromNBT(nbt);
    }

    public MemorizedRecipe(
            InventoryCraftingForestry craftMatrix,
            List<? extends Recipe<?>> recipes) {
        InventoryUtil.deepCopyInventoryContents(craftMatrix, this.craftMatrix);
        this.recipes.addAll(recipes);
    }

    public InventoryCraftingForestry getCraftMatrix() {
        return craftMatrix;
    }

    public void setCraftMatrix(InventoryCraftingForestry craftMatrix) {
        this.craftMatrix = craftMatrix;
    }

    public void incrementRecipe() {
        if (!recipes.isEmpty()) {
            selectedRecipe = (selectedRecipe + 1) % recipes.size();
        }
    }

    public void decrementRecipe() {
        if (!recipes.isEmpty()) {
            selectedRecipe = (selectedRecipe - 1 + recipes.size()) % recipes.size();
        }
    }

    public boolean hasRecipeConflict() {
        return recipes.size() > 1;
    }

    public void removeRecipeConflicts() {
        Recipe<?> selected = getSelectedRecipe();
        recipes.clear();
        recipeIds.clear();

        if (selected != null) {
            recipes.add(selected);
        }

        selectedRecipe = 0;
    }

    public ItemStack getOutputIcon() {
        Recipe<?> selected = getSelectedRecipe();
        if (selected == null) {
            return ItemStack.EMPTY;
        }

        return selected.getResultItem(RegistryAccess.EMPTY);
    }

    public ItemStack getCraftingResult(
            CraftingContainer inventoryCrafting,
            Level level) {
        Recipe<?> selected = getSelectedRecipe();

        if (selected == null) {
            return ItemStack.EMPTY;
        }

        return getCraftingResult(selected, inventoryCrafting, level);
    }

    @SuppressWarnings("unchecked")
    private static ItemStack getCraftingResult(
            Recipe<?> recipe,
            CraftingContainer inventoryCrafting,
            Level level) {
        Recipe<CraftingContainer> craftingRecipe =
                (Recipe<CraftingContainer>) recipe;

        if (!craftingRecipe.matches(inventoryCrafting, level)) {
            return ItemStack.EMPTY;
        }

        return craftingRecipe.assemble(
                inventoryCrafting,
                level.registryAccess());
    }

    public ItemStack getCraftingResult(
            InventoryCraftingForestry inventoryCrafting,
            Level level) {
        Recipe<?> selected = getSelectedRecipe();

        if (!(selected instanceof CraftingRecipe craftingRecipe)) {
            return ItemStack.EMPTY;
        }

        if (!craftingRecipe.matches(inventoryCrafting, level)) {
            return ItemStack.EMPTY;
        }

        return craftingRecipe.assemble(
                inventoryCrafting,
                level.registryAccess());
    }

    @Nullable
    public Recipe<?> getSelectedRecipe() {
        if (recipes.isEmpty()) {
            return null;
        }

        if (selectedRecipe < 0 || selectedRecipe >= recipes.size()) {
            selectedRecipe = 0;
        }

        return recipes.get(selectedRecipe);
    }

    public boolean hasRecipe(@Nullable Recipe<?> recipe) {
        return recipe != null && recipes.contains(recipe);
    }

    public void updateLastUse(long lastUsed) {
        this.lastUsed = lastUsed;
    }

    public long getLastUsed() {
        return lastUsed;
    }

    public void toggleLock() {
        locked = !locked;
    }

    public boolean isLocked() {
        return locked;
    }

    /**
     * Resolves saved recipe IDs after the level and recipe manager are available.
     */
    public void resolveRecipes(Level level) {
        if (recipeIds.isEmpty()) {
            return;
        }

        recipes.clear();

        for (ResourceLocation id : recipeIds) {
            level.getRecipeManager()
                    .byKey(id)
                    .ifPresent(recipes::add);
        }

        recipeIds.clear();

        if (selectedRecipe < 0 || selectedRecipe >= recipes.size()) {
            selectedRecipe = 0;
        }
    }

    @Override
    public final void readFromNBT(CompoundTag tag) {
        InventoryUtil.readFromNBT(craftMatrix, tag);

        lastUsed = tag.getLong("LastUsed");
        locked = tag.getBoolean("Locked");
        selectedRecipe = tag.getInt("SelectedRecipe");

        recipes.clear();
        recipeIds.clear();

        ListTag recipeList = tag.getList("Recipes", 8);
        for (int i = 0; i < recipeList.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(recipeList.getString(i));
            if (id != null) {
                recipeIds.add(id);
            }
        }
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        InventoryUtil.writeToNBT(craftMatrix, tag);

        tag.putLong("LastUsed", lastUsed);
        tag.putBoolean("Locked", locked);
        tag.putInt("SelectedRecipe", selectedRecipe);

        ListTag recipeList = new ListTag();

        if (!recipeIds.isEmpty()) {
            for (ResourceLocation id : recipeIds) {
                recipeList.add(StringTag.valueOf(id.toString()));
            }
        } else {
            for (Recipe<?> recipe : recipes) {
                ResourceLocation id = getRecipeId(recipe);
                if (id != null) {
                    recipeList.add(StringTag.valueOf(id.toString()));
                }
            }
        }

        tag.put("Recipes", recipeList);
        return tag;
    }

    @Override
    public void writeData(PacketBufferForestry data) {
        data.writeInventory(craftMatrix);
        data.writeBoolean(locked);
        data.writeVarInt(selectedRecipe);

        List<ResourceLocation> ids = getAllRecipeIds();
        data.writeVarInt(ids.size());

        for (ResourceLocation id : ids) {
            data.writeResourceLocation(id);
        }
    }

    @Override
    public void readData(PacketBufferForestry data) throws IOException {
        data.readInventory(craftMatrix);
        locked = data.readBoolean();
        selectedRecipe = data.readVarInt();

        recipes.clear();
        recipeIds.clear();

        int recipeCount = data.readVarInt();
        for (int i = 0; i < recipeCount; i++) {
            recipeIds.add(data.readResourceLocation());
        }
    }

    private List<ResourceLocation> getAllRecipeIds() {
        if (!recipeIds.isEmpty()) {
            return new ArrayList<>(recipeIds);
        }

        List<ResourceLocation> ids = new ArrayList<>();
        for (Recipe<?> recipe : recipes) {
            ResourceLocation id = getRecipeId(recipe);
            if (id != null) {
                ids.add(id);
            }
        }

        return ids;
    }

    @Nullable
    private ResourceLocation getRecipeId(Recipe<?> recipe) {
        // Recipe IDs are not exposed directly by Recipe<?> in 1.20.1.
        // Resolve against the level's recipe manager at the call site instead.
        return null;
    }
}
