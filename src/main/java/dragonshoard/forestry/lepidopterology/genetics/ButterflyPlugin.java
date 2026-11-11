package dragonshoard.forestry.lepidopterology.genetics;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.api.genetics.DatabaseMode;
import dragonshoard.forestry.api.lepidopterology.EnumFlutterType;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.forestry.api.lepidopterology.IButterfly;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.genetics.analyzer.DatabasePlugin;
import dragonshoard.forestry.core.genetics.analyzer.MutationsTab;
import dragonshoard.forestry.lepidopterology.ModuleLepidopterology;
import dragonshoard.forestry.registration.ItemRegistration;

@SideOnly(Side.CLIENT)
public class ButterflyPlugin extends DatabasePlugin<IButterfly> {
	public static final ButterflyPlugin INSTANCE = new ButterflyPlugin();

	protected final Map<String, ItemStack> iconStacks = new HashMap<>();

	private ButterflyPlugin() {
		super(new ButterflyDatabaseTab(DatabaseMode.ACTIVE),
			new ButterflyDatabaseTab(DatabaseMode.INACTIVE),
			new ButterflyProductsTab(),
			new MutationsTab(() -> ButterflyDefinition.Glasswing.getMemberStack(EnumFlutterType.COCOON)));
		NonNullList<ItemStack> butterflyList = NonNullList.create();
		ItemRegistration.BUTTERFLY_GE.get().addCreativeItems(butterflyList, false);
		for (ItemStack butterflyStack : butterflyList) {
			IAlleleButterflySpecies species = ButterflyGenome.getSpecies(butterflyStack);
			iconStacks.put(species.getUID(), butterflyStack);
		}
	}

	@Override
	public Map<String, ItemStack> getIndividualStacks() {
		return iconStacks;
	}

	@Override
	public List<String> getHints() {
		return Config.hints.get("flutterlyzer");
	}
}
