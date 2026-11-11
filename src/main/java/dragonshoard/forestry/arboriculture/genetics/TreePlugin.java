package dragonshoard.forestry.arboriculture.genetics;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.genetics.DatabaseMode;
import dragonshoard.forestry.arboriculture.ModuleArboriculture;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.genetics.analyzer.DatabasePlugin;
import dragonshoard.forestry.core.genetics.analyzer.MutationsTab;
import dragonshoard.forestry.core.genetics.analyzer.ProductsTab;
import dragonshoard.forestry.core.items.ItemFruit;
import dragonshoard.forestry.registration.ItemRegistration;

//TODO: Add support for the alyzer
@SideOnly(Side.CLIENT)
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
