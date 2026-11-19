package dragonshoard.binnie.botany.modules;

import dragonshoard.binnie.botany.Botany;
import dragonshoard.binnie.botany.items.ItemDatabaseBotany;
import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.Constants;
import dragonshoard.binnie.core.liquid.ManagerLiquid;
import dragonshoard.binnie.core.modules.BlankModule;
import dragonshoard.binnie.core.modules.BotanyModuleUIDs;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

@ForestryModule(moduleID = BotanyModuleUIDs.DATABASE, containerID = Constants.BOTANY_MOD_ID, name = "Database", unlocalizedDescription = "botany.module.database")
public class ModuleDatabase extends BlankModule {
	public static ItemDatabaseBotany database;

	public ModuleDatabase() {
		super(Constants.BOTANY_MOD_ID, BotanyModuleUIDs.FLOWERS);
	}

	@Override
	public void registerItemsAndBlocks() {
		database = new ItemDatabaseBotany();
		Botany.proxy.registerItem(database);
		OreDictionary.registerOre("binnie_database", database);
	}

	@Override
	public void registerRecipes() {
		RecipeManagers.carpenterManager.addRecipe(
			100,
			dragonshoard.binnie.LIQUID.getFluidStack(ManagerLiquid.WATER, 2000),
			ItemStack.EMPTY,
			new ItemStack(database),
			"X#X",
			"YEY",
			"RDR",
			'#', Blocks.GLASS_PANE,
			'X', Items.GOLD_INGOT,
			'Y', Items.GOLD_NUGGET,
			'R', Items.REDSTONE,
			'D', Items.DIAMOND,
			'E', Items.EMERALD
		);
	}
}
