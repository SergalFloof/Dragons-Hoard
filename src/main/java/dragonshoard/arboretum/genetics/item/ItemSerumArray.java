
package dragonshoard.arboretum.genetics.item;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.core.genetics.IGene;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosome;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.IItemSerum;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.genetics.Gene;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.arboretum.genetics.genetics.GeneArrayItem;
import dragonshoard.arboretum.genetics.genetics.IGeneItem;
import dragonshoard.arboretum.genetics.modules.ModuleCore;
import dragonshoard.core.util.Translator;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;

public class ItemSerumArray extends ItemGene implements IItemSerum {

    public ItemSerumArray() {
        super("serum_array");
    }

    public static ItemStack create(IGene gene) {
        ItemStack item = new ItemStack(ModuleCore.itemSerumArray);
        item.setDamageValue(item.getMaxDamage());

        GeneArrayItem geneItem = new GeneArrayItem(gene);
        geneItem.writeToItem(item);

        return item;
    }

    @Override
    public int getCharges(ItemStack stack) {
        return stack.getMaxDamage() - stack.getDamageValue();
    }

    @Override
    public int getMaxCharges(ItemStack stack) {
        return stack.getMaxDamage();
    }

    @Override
    public IGene[] getGenes(ItemStack stack) {
        GeneArrayItem geneItem = getGeneItem(stack);

        if (geneItem != null) {
            return geneItem.getGenes().toArray(new IGene[0]);
        }

        return new IGene[0];
    }

    @Nullable
    @Override
    public ISpeciesRoot getSpeciesRoot(ItemStack stack) {
        GeneArrayItem geneItem = getGeneItem(stack);

        if (geneItem != null) {
            return geneItem.getSpeciesRoot();
        }

        return null;
    }

    @Nullable
    @Override
    public IGene getGene(ItemStack stack, int chromosome) {
        GeneArrayItem geneItem = getGeneItem(stack);

        if (geneItem != null) {
            return geneItem.getGene(chromosome);
        }

        return null;
    }

    @Override
    public GeneArrayItem getGeneItem(ItemStack itemStack) {
        return new GeneArrayItem(itemStack);
    }

    /**
     * Adds the serum array variants to the genetics creative tab.
     */
    public void addCreativeVariants(List<ItemStack> items) {
        for (ISpeciesRoot root : AlleleManager.alleleRegistry.getSpeciesRoot().values()) {
            for (IIndividual template : root.getIndividualTemplates()) {
                if (template.isSecret()) {
                    continue;
                }

                IGeneItem geneItem = new GeneArrayItem();

                IChromosome[] chromosomes =
                        template.getGenome().getChromosomes();

                for (IChromosomeType type : root.getKaryotype()) {
                    int index = type.ordinal();

                    if (index >= 0 && index < chromosomes.length) {
                        IChromosome chromosome = chromosomes[index];

                        if (chromosome != null) {
                            IAllele active = chromosome.getActiveAllele();
                            geneItem.addGene(new Gene(active, type, root));
                        }
                    }
                }

                ItemStack array = new ItemStack(this);
                geneItem.writeToItem(array);
                items.add(array);
            }
        }
    }

    @Override
    public Component getName(ItemStack itemStack) {
        GeneArrayItem geneItem = getGeneItem(itemStack);

        if (geneItem != null) {
            ISpeciesRoot speciesRoot = geneItem.getSpeciesRoot();

            if (speciesRoot != null) {
                ManagerGenetics genetics =
                        ForestryManagerBase.getManager(ManagerGenetics.class);

                return Component.literal(
                        genetics.getSystem(speciesRoot).getDescriptor()
                                + " "
                                + Translator.translateToLocal(
                                        "genetics.item.gene.serum.array"
                                )
                );
            }
        }

        return Component.literal(
                Translator.translateToLocal(
                        "genetics.item.gene.serum.array.corrupted"
                )
        );
    }

    @Override
    public ItemStack addGene(ItemStack stack, IGene gene) {
        IGeneItem geneItem = getGeneItem(stack);

        Preconditions.checkNotNull(
                geneItem,
                "Cannot add gene to itemStack that is not a valid serum array."
        );

        geneItem.addGene(gene);
        geneItem.writeToItem(stack);

        return stack;
    }
}
