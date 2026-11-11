package forestry.apiculture.genetics;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import forestry.api.apiculture.IAlleleBeeSpecies;
import forestry.api.apiculture.IBee;
import forestry.api.genetics.DatabaseMode;
import forestry.apiculture.items.EnumHoneyComb;
import forestry.apiculture.items.ItemBeeGE;
import forestry.core.config.Config;
import forestry.core.genetics.analyzer.DatabasePlugin;
import forestry.core.genetics.analyzer.MutationsTab;
import forestry.core.genetics.analyzer.ProductsTab;
import forestry.registration.ItemRegistration;

@SideOnly(Side.CLIENT)
public class BeePlugin extends DatabasePlugin<IBee> {
	public static final BeePlugin INSTANCE = new BeePlugin();

	protected final Map<String, ItemStack> iconStacks = new HashMap<>();

	private BeePlugin() {
	    super(
	            new BeeDatabaseTab(DatabaseMode.ACTIVE),
	            new BeeDatabaseTab(DatabaseMode.INACTIVE),
	            new ProductsTab(() ->
	                    ItemRegistration.BEE_COMBS.get()
	                            .get(EnumHoneyComb.HONEY, 1)),
	            new MutationsTab(() ->
	                    new ItemStack(ItemRegistration.FRAME_IMPREGNATED.get()))
	    );

	    NonNullList<ItemStack> beeList = NonNullList.create();

	    ((ItemBeeGE) ItemRegistration.BEE_DRONE_GE.get())
	            .addCreativeItems(beeList, false);

	    for (ItemStack beeStack : beeList) {
	        IAlleleBeeSpecies species = BeeGenome.getSpecies(beeStack);

	        if (species != null) {
	            iconStacks.put(species.getUID(), beeStack);
	        }
	    }
	}

	@Override
	public Map<String, ItemStack> getIndividualStacks() {
		return iconStacks;
	}

	@Override
	public List<String> getHints() {
		return Config.hints.get("beealyzer");
	}
}
