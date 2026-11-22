package dragonshoard.forestry.genetics.item;

import dragonshoard.binnie.core.api.genetics.IGene;
import dragonshoard.binnie.core.api.genetics.IItemAnalysable;
import dragonshoard.binnie.core.util.I18N;

import com.google.common.base.Preconditions;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeChromosome;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.forestry.core.ModId;
import dragonshoard.forestry.core.genetics.Gene;
import dragonshoard.forestry.core.items.ItemCore;
import dragonshoard.forestry.genetics.CreativeTabGenetics;
import dragonshoard.forestry.genetics.api.IItemChargeable;
import dragonshoard.forestry.genetics.genetics.GeneItem;
import dragonshoard.forestry.genetics.genetics.SequencerItem;
import dragonshoard.forestry.genetics.modules.ModuleCore;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemSequence extends ItemCore implements IItemAnalysable, IItemChargeable {
	public ItemSequence() {
		super("sequence");
		this.setMaxStackSize(1);
		this.setMaxDamage(5);
		this.setCreativeTab(CreativeTabGenetics.INSTANCE);
	}

	public static ItemStack create(final IGene gene) {
		return create(gene, false);
	}

	public static ItemStack create(final IGene gene, final boolean sequenced) {
		final ItemStack item = new ItemStack(ModuleCore.itemSequencer);
		item.setItemDamage(sequenced ? 0 : item.getMaxDamage());
		final SequencerItem seq = new SequencerItem(gene);
		seq.writeToItem(item);
		return item;
	}

	@Override
	public String getItemStackDisplayName(ItemStack itemstack) {
		GeneItem gene = GeneItem.create(itemstack);
		if (gene == null) {
			return Translator.translateToLocal("genetics.item.sequence.corrupted.name");
		} else {
			return gene.getBreedingSystem().getDescriptor() + ' ' + Translator.translateToLocal("genetics.item.sequence.name");
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack itemStack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
		tooltip.add(Translator.translateToLocal("genetics.item.sequence." + (5 - itemStack.getItemDamage() % 6)));
		SequencerItem gene = SequencerItem.create(itemStack);
		if (gene != null) {
			if (gene.isAnalysed()) {
				gene.getInfo(tooltip);
			} else {
				tooltip.add('<' + Translator.translateToLocal(ModId.GENETICS, "item.sequence.unknown") + '>');
			}
			int seq = gene.getSequenced();
			if (seq == 0) {
				tooltip.add(Translator.translateToLocal(ModId.GENETICS, "item.sequence.unsequenced"));
			} else if (seq < 100) {
				tooltip.add(Translator.translateToLocal(ModId.GENETICS, "item.sequence.partially", I18N.getPercentFormat().format(seq / 100.0)));
			} else {
				tooltip.add(Translator.translateToLocal(ModId.GENETICS, "item.sequence.sequenced"));
			}
		}
	}

	@Override
	public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
		if (this.isInCreativeTab(tab)) {
			if (ForestryAPI.moduleManager.isModuleEnabled("forestry", "apiculture")) {
				final IAlleleBeeSpecies species = (IAlleleBeeSpecies) AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.speciesMeadows");
				Preconditions.checkNotNull(species);
				items.add(create(new Gene(species, EnumBeeChromosome.SPECIES, BeeManager.beeRoot), false));
			} else if (ForestryAPI.moduleManager.isModuleEnabled("forestry", "arboriculture")) {
				final IAlleleTreeSpecies species = (IAlleleTreeSpecies) AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.treeOak");
				Preconditions.checkNotNull(species);
				items.add(create(new Gene(species, EnumTreeChromosome.SPECIES, TreeManager.treeRoot), false));
			} else if (ForestryAPI.moduleManager.isModuleEnabled("forestry", "lepidopterology")) {
				final IAlleleButterflySpecies species = (IAlleleButterflySpecies) AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.lepiAurora");
				Preconditions.checkNotNull(species);
				items.add(create(new Gene(species, EnumButterflyChromosome.SPECIES, ButterflyManager.butterflyRoot), false));
			}
		}
	}

	@Override
	public boolean isAnalysed(final ItemStack stack) {
		final SequencerItem seq = SequencerItem.create(stack);
		return seq != null && seq.isAnalysed();
	}

	@Override
	public ItemStack analyse(final ItemStack stack) {
		final SequencerItem seq = SequencerItem.create(stack);
		if (seq == null) {
			return stack;
		}
		seq.setAnalysed(true);
		seq.writeToItem(stack);
		return stack;
	}

	@Override
	public float getAnalyseTimeMult(final ItemStack stack) {
		return 1.0f;
	}

	@Override
	public int getCharges(final ItemStack stack) {
		return stack.getMaxDamage() - stack.getItemDamage();
	}

	@Override
	public int getMaxCharges(ItemStack stack) {
		return stack.getMaxDamage();
	}

	@Override
	public ISpeciesRoot getSpeciesRoot(ItemStack stack) {
		final SequencerItem seq = SequencerItem.create(stack);
		if (seq == null) {
			return null;
		}
		return seq.getSpeciesRoot();
	}
}
