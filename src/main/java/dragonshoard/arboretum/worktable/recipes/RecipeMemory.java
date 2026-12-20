
package dragonshoard.arboretum.worktable.recipes;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.INbtWritable;
import dragonshoard.arboretum.core.network.IStreamable;
import dragonshoard.arboretum.core.network.PacketBufferForestry;

import java.io.IOException;
import java.util.LinkedList;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

public class RecipeMemory implements INbtWritable, IStreamable {
    private static final int CAPACITY = 9;

    private final LinkedList<MemorizedRecipe> memorizedRecipes;
    private long lastUpdate;

    public RecipeMemory() {
        memorizedRecipes = new LinkedList<>();
    }

    public RecipeMemory(CompoundTag nbt) {
        memorizedRecipes = new LinkedList<>();

        if (!nbt.contains("RecipeMemory", CompoundTag.TAG_LIST)) {
            return;
        }

        ListTag recipeList = nbt.getList("RecipeMemory", CompoundTag.TAG_COMPOUND);
        for (int i = 0; i < recipeList.size(); i++) {
            MemorizedRecipe recipe = new MemorizedRecipe(recipeList.getCompound(i));
            if (recipe.getSelectedRecipe() != null) {
                memorizedRecipes.add(recipe);
            }
        }
    }

    public long getLastUpdate() {
        return lastUpdate;
    }

    public void memorizeRecipe(long worldTime, MemorizedRecipe recipe) {
        if (recipe.getSelectedRecipe() == null) {
            return;
        }

        lastUpdate = worldTime;
        recipe.updateLastUse(lastUpdate);

        if (recipe.hasRecipeConflict()) {
            recipe.removeRecipeConflicts();
        }

        MemorizedRecipe existing = getExistingMemorizedRecipe(recipe.getSelectedRecipe());
        if (existing != null) {
            updateExistingRecipe(existing, recipe);
            return;
        }

        if (memorizedRecipes.size() < CAPACITY) {
            memorizedRecipes.add(recipe);
        } else {
            MemorizedRecipe oldest = getOldestUnlockedRecipe();
            if (oldest != null) {
                memorizedRecipes.remove(oldest);
                memorizedRecipes.add(recipe);
            }
        }
    }

    private void updateExistingRecipe(
            MemorizedRecipe existingRecipe,
            MemorizedRecipe updatedRecipe) {
        if (existingRecipe.isLocked() != updatedRecipe.isLocked()) {
            updatedRecipe.toggleLock();
        }

        int index = memorizedRecipes.indexOf(existingRecipe);
        if (index >= 0) {
            memorizedRecipes.set(index, updatedRecipe);
        }
    }

    @Nullable
    private MemorizedRecipe getOldestUnlockedRecipe() {
        MemorizedRecipe oldest = null;

        for (MemorizedRecipe existing : memorizedRecipes) {
            if (existing.isLocked()) {
                continue;
            }

            if (oldest == null || existing.getLastUsed() < oldest.getLastUsed()) {
                oldest = existing;
            }
        }

        return oldest;
    }

    @Nullable
    public MemorizedRecipe getRecipe(int recipeIndex) {
        if (recipeIndex < 0 || recipeIndex >= memorizedRecipes.size()) {
            return null;
        }

        return memorizedRecipes.get(recipeIndex);
    }

    public ItemStack getRecipeDisplayOutput(int recipeIndex) {
        MemorizedRecipe recipe = getRecipe(recipeIndex);
        return recipe == null ? ItemStack.EMPTY : recipe.getOutputIcon();
    }

    public boolean isLocked(int recipeIndex) {
        MemorizedRecipe recipe = getRecipe(recipeIndex);
        return recipe != null && recipe.isLocked();
    }

    public void toggleLock(long worldTime, int recipeIndex) {
        lastUpdate = worldTime;

        if (recipeIndex >= 0 && recipeIndex < memorizedRecipes.size()) {
            memorizedRecipes.get(recipeIndex).toggleLock();
        }
    }

    @Nullable
    private MemorizedRecipe getExistingMemorizedRecipe(@Nullable Recipe<?> recipe) {
        if (recipe != null) {
            for (MemorizedRecipe memorizedRecipe : memorizedRecipes) {
                if (memorizedRecipe.hasRecipe(recipe)) {
                    return memorizedRecipe;
                }
            }
        }

        return null;
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        ListTag recipeList = new ListTag();

        for (MemorizedRecipe recipe : memorizedRecipes) {
            if (recipe != null && recipe.getSelectedRecipe() != null) {
                CompoundTag recipeNbt = new CompoundTag();
                recipe.writeToNBT(recipeNbt);
                recipeList.add(recipeNbt);
            }
        }

        nbt.put("RecipeMemory", recipeList);
        return nbt;
    }

    @Override
    public void writeData(PacketBufferForestry data) {
        data.writeStreamables(memorizedRecipes);
    }

    @Override
    public void readData(PacketBufferForestry data) throws IOException {
        data.readStreamables(memorizedRecipes, MemorizedRecipe::new);
    }
}
