package dragonshoard.forestry.genetics.item;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.api.genetics.IBreedingSystem;
import dragonshoard.binnie.core.api.genetics.IGene;
import dragonshoard.binnie.core.util.I18N;

import com.google.common.base.Preconditions;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.genetics.Gene;
import dragonshoard.forestry.genetics.api.IItemSerum;
import dragonshoard.forestry.genetics.genetics.GeneItem;
import dragonshoard.forestry.genetics.genetics.IGeneItem;
import dragonshoard.forestry.genetics.modules.ModuleCore;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

public class ItemSerum extends ItemGene implements IItemSerum {
	public ItemSerum() {
		super("serum");
		this.setMaxDamage(16);
	}

	public static ItemStack create(final IGene gene) {
		final ItemStack item = new ItemStack(ModuleCore.itemSerum);
		item.setItemDamage(item.getMaxDamage());
		final GeneItem seq = new GeneItem(gene);
		seq.writeToItem(item);
		return item;
	}

	@Override
	public int getCharges(ItemStack stack) {
		return stack.getMaxDamage() - stack.getItemDamage();
	}

	@Override
	public int getMaxCharges(ItemStack stack) {
		return stack.getMaxDamage();
	}

	@Override
	public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
		if (this.isInCreativeTab(tab)) {
			for (ISpeciesRoot root : AlleleManager.alleleRegistry.getSpeciesRoot().values()) {
				Map<IChromosomeType, List<IAllele>> chromosomeMap = dragonshoard.binnie.GENETICS.getChromosomeMap(root);
				if (chromosomeMap != null) {
					for (Map.Entry<IChromosomeType, List<IAllele>> entry : chromosomeMap.entrySet()) {
						IChromosomeType chromosome = entry.getKey();
						for (final IAllele allele : entry.getValue()) {
							Gene gene = Gene.create(allele, chromosome, root);
							IGeneItem geneItem = new GeneItem(gene);
							ItemStack stack = new ItemStack(this);
							geneItem.writeToItem(stack);
							items.add(stack);
						}
					}
				}
			}
		}
	}

	@Override
	public IGene[] getGenes(ItemStack stack) {
		GeneItem geneItem = this.getGeneItem(stack);
		if (geneItem == null) {
			return new IGene[0];
		}
		return new IGene[]{geneItem.getGene()};
	}

	@Override
	public ISpeciesRoot getSpeciesRoot(ItemStack stack) {
		GeneItem geneItem = this.getGeneItem(stack);
		if (geneItem == null) {
			return null;
		}
		return geneItem.getSpeciesRoot();
	}

	@Override
	public IGene getGene(ItemStack stack, int chromosome) {
		GeneItem geneItem = this.getGeneItem(stack);
		if (geneItem == null) {
			return null;
		}
		return geneItem.getGene();
	}

	@Override
	@Nullable
	public GeneItem getGeneItem(ItemStack itemStack) {
		return GeneItem.create(itemStack);
	}

	@Override
	public String getItemStackDisplayName(ItemStack itemstack) {
		GeneItem gene = this.getGeneItem(itemstack);
		if (gene != null && gene.getSpeciesRoot() != null) {
			IBreedingSystem system = dragonshoard.binnie.GENETICS.getSystem(gene.getSpeciesRoot());
			return system.getDescriptor() + ' ' + Translator.translateToLocal("genetics.item.gene.serum");
		} else {
			return Translator.translateToLocal("genetics.item.gene.serum.corrupted");
		}
	}

	@Override
	public ItemStack addGene(ItemStack stack, IGene gene) {
		final IGeneItem geneI = this.getGeneItem(stack);
		Preconditions.checkNotNull(geneI, "Cannot add gene to itemStack that is not a valid serum.");
		geneI.addGene(gene);
		geneI.writeToItem(stack);
		return stack;
	}
}
