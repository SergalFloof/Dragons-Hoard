
package dragonshoard.arboretum.genetics.item;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.core.genetics.IGene;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IItemSerum;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.genetics.Gene;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.arboretum.genetics.genetics.GeneItem;
import dragonshoard.arboretum.genetics.genetics.IGeneItem;
import dragonshoard.arboretum.genetics.modules.ModuleCore;
import dragonshoard.core.util.Translator;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

public class ItemSerum extends ItemGene implements IItemSerum {

    public ItemSerum() {
        super("serum");
    }

    public static ItemStack create(IGene gene) {
        ItemStack item = new ItemStack(ModuleCore.itemSerum);

        item.setDamageValue(item.getMaxDamage());

        GeneItem geneItem = new GeneItem(gene);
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
        GeneItem geneItem = getGeneItem(stack);

        if (geneItem == null) {
            return new IGene[0];
        }

        return new IGene[]{geneItem.getGene()};
    }

    @Override
    public ISpeciesRoot getSpeciesRoot(ItemStack stack) {
        GeneItem geneItem = getGeneItem(stack);

        if (geneItem == null) {
            return null;
        }

        return geneItem.getSpeciesRoot();
    }

    @Nullable
    @Override
    public IGene getGene(ItemStack stack, int chromosome) {
        GeneItem geneItem = getGeneItem(stack);

        if (geneItem == null) {
            return null;
        }

        return geneItem.getGene();
    }

    @Nullable
    @Override
    public GeneItem getGeneItem(ItemStack itemStack) {
        return GeneItem.create(itemStack);
    }

    @Override
    public Component getName(ItemStack itemStack) {
        GeneItem gene = getGeneItem(itemStack);

        if (gene != null && gene.getSpeciesRoot() != null) {
            ManagerGenetics genetics =
                    ForestryManagerBase.getManager(ManagerGenetics.class);

            return Component.literal(
                    genetics.getSystem(gene.getSpeciesRoot()).getDescriptor()
                            + " "
                            + Translator.translateToLocal(
                                    "genetics.item.gene.serum"
                            )
            );
        }

        return Component.literal(
                Translator.translateToLocal(
                        "genetics.item.gene.serum.corrupted"
                )
        );
    }

    @Override
    public ItemStack addGene(ItemStack stack, IGene gene) {
        IGeneItem geneItem = getGeneItem(stack);

        Preconditions.checkNotNull(
                geneItem,
                "Cannot add gene to itemStack that is not a valid serum."
        );

        geneItem.addGene(gene);
        geneItem.writeToItem(stack);

        return stack;
    }

    /**
     * Adds every registered allele to the creative inventory.
     *
     * This method is intended to be called by the modern creative-tab
     * registration callback.
     */
    public void addCreativeVariants(List<ItemStack> items) {
        ManagerGenetics genetics =
                ForestryManagerBase.getManager(ManagerGenetics.class);

        for (ISpeciesRoot root : AlleleManager.alleleRegistry
                .getSpeciesRoot().values()) {

            Map<IChromosomeType, List<IAllele>> chromosomeMap =
                    genetics.getChromosomeMap(root);

            if (chromosomeMap == null) {
                continue;
            }

            for (Map.Entry<IChromosomeType, List<IAllele>> entry
                    : chromosomeMap.entrySet()) {

                IChromosomeType chromosome = entry.getKey();

                for (IAllele allele : entry.getValue()) {
                    Gene gene = Gene.create(allele, chromosome, root);
                    ItemStack stack = new ItemStack(this);

                    new GeneItem(gene).writeToItem(stack);
                    items.add(stack);
                }
            }
        }
    }
}
