
package dragonshoard.arboretum.factory.machines.brewery.recipes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.arboriculture.recipes.IBreweryCrafting;
import dragonshoard.arboretum.api.core.INbtWritable;

public class BreweryCrafting implements INbtWritable, IBreweryCrafting {

    @Nullable
    private FluidStack inputFluid;

    private final ItemStack[] inputGrains;
    private final ItemStack ingredient;
    private final ItemStack yeast;

    public BreweryCrafting(
            @Nullable final FluidStack inputFluid,
            final ItemStack ingredient,
            @Nullable final ItemStack[] inputGrains,
            final ItemStack yeast
    ) {
        this.inputFluid = inputFluid;
        this.inputGrains = new ItemStack[] {
                getStack(inputGrains, 0),
                getStack(inputGrains, 1),
                getStack(inputGrains, 2)
        };
        this.ingredient = ingredient;
        this.yeast = yeast;
    }

    public static BreweryCrafting create(final CompoundTag nbt) {
        final FluidStack inputFluid = nbt.contains(
                "fluid",
                CompoundTag.TAG_COMPOUND
        )
                ? FluidStack.loadFluidStackFromNBT(nbt.getCompound("fluid"))
                : null;

        final ItemStack ingredient = ItemStack.of(
                nbt.getCompound("ingr")
        );

        final ItemStack[] inputGrains = new ItemStack[] {
                ItemStack.of(nbt.getCompound("in1")),
                ItemStack.of(nbt.getCompound("in2")),
                ItemStack.of(nbt.getCompound("in3"))
        };

        final ItemStack yeast = ItemStack.of(
                nbt.getCompound("yeast")
        );

        return new BreweryCrafting(
                inputFluid,
                ingredient,
                inputGrains,
                yeast
        );
    }

    private static ItemStack getStack(
            @Nullable final ItemStack[] stacks,
            final int index
    ) {
        if (stacks == null || index >= stacks.length || stacks[index] == null) {
            return ItemStack.EMPTY;
        }

        return stacks[index];
    }

    @Override
    public boolean hasInputGrainsEmpty() {
        return this.inputGrains[0].isEmpty()
                && this.inputGrains[1].isEmpty()
                && this.inputGrains[2].isEmpty();
    }

    @Override
    public CompoundTag writeToNBT(final CompoundTag nbt) {
        if (this.inputFluid != null) {
            final CompoundTag fluidTag = new CompoundTag();
            this.inputFluid.writeToNBT(fluidTag);
            nbt.put("fluid", fluidTag);
        } else {
            nbt.remove("fluid");
        }

        nbt.put("ingr", this.getNBT(this.ingredient));
        nbt.put("in1", this.getNBT(this.inputGrains[0]));
        nbt.put("in2", this.getNBT(this.inputGrains[1]));
        nbt.put("in3", this.getNBT(this.inputGrains[2]));
        nbt.put("yeast", this.getNBT(this.yeast));

        return nbt;
    }

    private CompoundTag getNBT(final ItemStack stack) {
        if (stack.isEmpty()) {
            return new CompoundTag();
        }

        return stack.save(new CompoundTag());
    }

    @Nullable
    @Override
    public FluidStack getInputFluid() {
        return this.inputFluid;
    }

    @Override
    public ItemStack[] getInputGrains() {
        return this.inputGrains;
    }

    @Override
    public ItemStack getIngredient() {
        return this.ingredient;
    }

    @Override
    public ItemStack getYeast() {
        return this.yeast;
    }

    public void setInputFluid(@Nullable final FluidStack inputFluid) {
        this.inputFluid = inputFluid;
    }
}
