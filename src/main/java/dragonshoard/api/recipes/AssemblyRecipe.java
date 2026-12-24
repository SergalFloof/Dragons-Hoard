package dragonshoard.api.recipes;

import java.util.Set;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@Deprecated
public abstract class AssemblyRecipe implements Comparable<AssemblyRecipe> {

    private ResourceLocation name;

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        AssemblyRecipe that = (AssemblyRecipe) object;
        return name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public int compareTo(AssemblyRecipe other) {
        return name.toString().compareTo(other.name.toString());
    }

    public AssemblyRecipe setRegistryName(ResourceLocation name) {
        this.name = name;
        return this;
    }

    @Nullable
    public ResourceLocation getRegistryName() {
        return name;
    }

    public abstract Set<ItemStack> getOutputs(NonNullList<ItemStack> items);

    public abstract Set<ItemStack> getOutputPreviews();

    public abstract Set<IngredientStack> getInputsFor(@Nonnull ItemStack itemStack);

    public abstract long getRequiredMicroJoulesFor(@Nonnull ItemStack itemStack);
}