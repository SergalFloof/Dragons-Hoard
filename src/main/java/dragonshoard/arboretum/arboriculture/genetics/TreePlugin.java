package dragonshoard.arboretum.arboriculture.genetics;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.genetics.DatabaseMode;
import dragonshoard.arboretum.arboriculture.ModuleArboriculture;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.genetics.analyzer.DatabasePlugin;
import dragonshoard.arboretum.core.genetics.analyzer.MutationsTab;
import dragonshoard.arboretum.core.genetics.analyzer.ProductsTab;
import dragonshoard.arboretum.core.items.ItemFruit;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

//TODO: Add support for the alyzer
@OnlyIn(Dist.CLIENT)
public class TreePlugin extends DatabasePlugin<ITree> {
	public static final TreePlugin INSTANCE = new TreePlugin();
	protected final Map<String, ItemStack> iconStacks = new HashMap<>();

	private TreePlugin() {
	    super(
	        new TreeDatabaseTab(DatabaseMode.ACTIVE),
	        new TreeDatabaseTab(DatabaseMode.INACTIVE),
	        new ProductsTab(ItemFruit.EnumFruit.CHERRY::getStack),
	        new MutationsTab(() -> new ItemStack(ItemRegistration.GRAFTER.get()))
	    );

	    NonNullList<ItemStack> treeList = NonNullList.create();
	    ItemRegistration.SAPLING.get().addCreativeItems(treeList, false);

	    for (ItemStack treeStack : treeList) {
	        IAlleleTreeSpecies species = TreeGenome.getSpecies(treeStack);
	        iconStacks.put(species.getUID(), treeStack);
	    }
	}

	@Override
	public Map<String, ItemStack> getIndividualStacks() {
		return iconStacks;
	}

	@Override
	public List<String> getHints() {
		return Config.hints.get("treealyzer");
	}
}
