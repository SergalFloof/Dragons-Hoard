
package dragonshoard.forestry.genetics.genetics;

import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.genetics.IGene;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.genetics.Gene;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.modules.ForestryManagerBase;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class GeneItem implements INbtWritable, IGeneItem {

    private IGene gene;

    public GeneItem(IGene gene) {
        this.gene = gene;
    }

    @Nullable
    public static GeneItem create(ItemStack stack) {
        CompoundTag tagCompound = stack.getTag();

        if (tagCompound != null
            && tagCompound.contains("gene", Tag.TAG_COMPOUND)) {

            CompoundTag geneNbt = tagCompound.getCompound("gene");
            Gene gene = Gene.create(geneNbt);

            return new GeneItem(gene);
        }

        return null;
    }

    @Override
    public void writeToItem(ItemStack stack) {
        CompoundTag nbt = stack.getTag();

        if (nbt == null) {
            nbt = new CompoundTag();
        }

        writeToNBT(nbt);
        stack.setTag(nbt);
    }

    @Override
    public int getColor(int renderPass) {
        if (renderPass == 2) {
            return getBreedingSystem().getColour();
        }

        return 0xffffff;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getInfo(List<String> list) {
        String chromosomeName =
            getBreedingSystem().getChromosomeName(gene.getChromosome());

        list.add(
            ChatFormatting.GOLD + chromosomeName
                + ChatFormatting.GRAY + ": " + gene.getName()
        );
    }

    public IBreedingSystem getBreedingSystem() {
        ManagerGenetics genetics =
            ForestryManagerBase.getManager(ManagerGenetics.class);

        return genetics.getSystem(gene.getSpeciesRoot());
    }

    public IGene getGene() {
        return gene;
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        CompoundTag geneNBT = gene.getNBTTagCompound();
        nbt.put("gene", geneNBT);
        return nbt;
    }

    @Override
    public ISpeciesRoot getSpeciesRoot() {
        return gene.getSpeciesRoot();
    }

    @Override
    public void addGene(IGene gene) {
        this.gene = gene;
    }
}
