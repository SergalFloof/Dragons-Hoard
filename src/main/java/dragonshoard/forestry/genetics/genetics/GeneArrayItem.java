
package dragonshoard.forestry.genetics.genetics;

import dragonshoard.forestry.api.core.INbtReadable;
import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.genetics.IGene;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.genetics.Gene;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.ChatFormatting;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class GeneArrayItem implements INbtReadable, INbtWritable, IGeneItem {

    private static final String GENES_NBT = "genes";

    private final List<IGene> genes;

    public GeneArrayItem(ItemStack stack) {
        genes = new ArrayList<>();
        readFromNBT(stack.getTag());
    }

    public GeneArrayItem(IGene gene) {
        genes = new ArrayList<>();
        addGene(gene);
    }

    public GeneArrayItem() {
        genes = new ArrayList<>();
    }

    @Override
    public int getColor(int renderPass) {
        if (renderPass == 2) {
            IBreedingSystem breedingSystem = getBreedingSystem();

            if (breedingSystem != null) {
                return breedingSystem.getColour();
            }
        }

        return 0xffffff;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getInfo(List<String> list) {
        List<String> totalList = new ArrayList<>();

        IBreedingSystem breedingSystem = getBreedingSystem();

        if (breedingSystem != null) {
            for (IGene gene : genes) {
                String chromosomeName =
                    breedingSystem.getChromosomeName(gene.getChromosome());

                totalList.add(
                    ChatFormatting.GOLD + chromosomeName
                        + ChatFormatting.GRAY + ": " + gene.getName()
                );
            }
        }

        if (totalList.size() < 4 || Screen.hasShiftDown()) {
            list.addAll(totalList);
        } else {
            list.add(totalList.get(0));
            list.add(totalList.get(1));
            list.add(
                (totalList.size() - 2) + " "
                    + Translator.translateToLocal(
                        "genetics.item.gene.more.genes"
                    )
            );
        }
    }

    @Nullable
    public IBreedingSystem getBreedingSystem() {
        if (genes.isEmpty()) {
            return null;
        }

        ManagerGenetics genetics =
            ForestryManagerBase.getManager(ManagerGenetics.class);

        IBreedingSystem system =
            genetics.getSystem(genes.get(0).getSpeciesRoot().getUID());

        return system != null ? system : genetics.getFirstActiveSystem();
    }

    public List<IGene> getGenes() {
        return genes;
    }

    @Override
    public void readFromNBT(@Nullable CompoundTag nbt) {
        genes.clear();

        if (nbt == null) {
            return;
        }

        ListTag list = nbt.getList(GENES_NBT, Tag.TAG_COMPOUND);

        for (int i = 0; i < list.size(); ++i) {
            Gene gene = Gene.create(list.getCompound(i));
            genes.add(gene);
        }
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        if (genes.isEmpty()) {
            return nbt;
        }

        ListTag list = new ListTag();

        for (IGene gene : genes) {
            list.add(gene.getNBTTagCompound());
        }

        nbt.put(GENES_NBT, list);
        return nbt;
    }

    @Override
    @Nullable
    public ISpeciesRoot getSpeciesRoot() {
        if (genes.isEmpty()) {
            return null;
        }

        return genes.get(0).getSpeciesRoot();
    }

    @Nullable
    public IGene getGene(int chromosome) {
        for (IGene gene : genes) {
            if (gene.getChromosome().ordinal() == chromosome) {
                return gene;
            }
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
    public void addGene(IGene gene) {
        IGene existingGene = getGene(gene.getChromosome().ordinal());

        if (existingGene != null) {
            genes.remove(existingGene);
        }

        genes.add(gene);
    }
}
