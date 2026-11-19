package dragonshoard.binnie.botany.modules;

import dragonshoard.binnie.botany.Botany;
import dragonshoard.binnie.botany.CreativeTabBotany;
import dragonshoard.binnie.botany.api.genetics.EnumFlowerColor;
import dragonshoard.binnie.botany.blocks.BlockCeramic;
import dragonshoard.binnie.botany.blocks.BlockCeramicBrick;
import dragonshoard.binnie.botany.blocks.BlockCeramicPatterned;
import dragonshoard.binnie.botany.blocks.BlockStainedGlass;
import dragonshoard.binnie.botany.items.BotanyItems;
import dragonshoard.binnie.botany.items.CeramicItems;
import dragonshoard.binnie.botany.items.ItemCeramic;
import dragonshoard.binnie.botany.items.ItemCeramicBrick;
import dragonshoard.binnie.botany.items.ItemClay;
import dragonshoard.binnie.botany.items.ItemPigment;
import dragonshoard.binnie.botany.items.ItemStainedGlass;
import dragonshoard.binnie.botany.recipes.CeramicTileRecipe;
import dragonshoard.binnie.botany.recipes.PigmentRecipe;
import dragonshoard.binnie.core.Constants;
import dragonshoard.binnie.core.block.TileEntityMetadata;
import dragonshoard.binnie.core.item.ItemMisc;
import dragonshoard.binnie.core.modules.BlankModule;
import dragonshoard.binnie.core.modules.BotanyModuleUIDs;
import dragonshoard.binnie.core.util.RecipeUtil;
import dragonshoard.binnie.design.items.ItemDesign;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.modules.ForestryModule;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;

@ForestryModule(moduleID = BotanyModuleUIDs.CERAMIC, containerID = Constants.BOTANY_MOD_ID, name = "Ceramic", unlocalizedDescription = "botany.module.ceramic")
public class ModuleCeramic extends BlankModule {
	public static BlockCeramic ceramic;
	public static BlockCeramicPatterned ceramicTile;
	public static BlockStainedGlass stained;
	public static BlockCeramicBrick ceramicBrick;

	public static ItemPigment pigment;
	public static ItemClay clay;
	public static ItemMisc misc;

	public ModuleCeramic() {
		super(Constants.BOTANY_MOD_ID, BotanyModuleUIDs.CORE);
	}

	@Override
	public void registerItemsAndBlocks() {
		ceramic = new BlockCeramic();
		stained = new BlockStainedGlass();
		ceramicTile = new BlockCeramicPatterned();
		ceramicBrick = new BlockCeramicBrick();

		misc = new ItemMisc(CreativeTabBotany.INSTANCE, CeramicItems.values(), "misc_ceramic");
		pigment = new ItemPigment();
		clay = new ItemClay();

		Botany.proxy.registerBlock(ceramic, new ItemCeramic(ceramic));
		Botany.proxy.registerBlock(stained, new ItemStainedGlass(stained));
		Botany.proxy.registerBlock(ceramicTile, new ItemDesign(ceramicTile));
		Botany.proxy.registerBlock(ceramicBrick, new ItemCeramicBrick(ceramicBrick));

		Botany.proxy.registerItem(pigment);
		Botany.proxy.registerItem(clay);
		Botany.proxy.registerItem(misc);

		OreDictionary.registerOre("blockGlass", stained);
		OreDictionary.registerOre("pigment", pigment);
	}

	@Override
	public void registerRecipes() {
		RecipeUtil recipeUtil = new RecipeUtil(Constants.BOTANY_MOD_ID);
		ForgeRegistries.RECIPES.register(new CeramicTileRecipe());

		if (ForestryAPI.moduleManager.isModuleEnabled(Constants.BOTANY_MOD_ID, BotanyModuleUIDs.GARDENING)) {
			recipeUtil.addShapelessRecipe("mortar_old", CeramicItems.MORTAR.get(1), BotanyItems.MORTAR.get(1));
		}

		recipeUtil.addShapelessRecipe("pigment_black", new ItemStack(pigment, 2, EnumFlowerColor.Black.ordinal()), "pigment", "pigment", "dyeBlack");

		recipeUtil.addRecipe("mortar", CeramicItems.MORTAR.get(6),
			" c ",
			"cgc",
			" c ",
			'c', Items.CLAY_BALL,
			'g', Blocks.GRAVEL);
		for (EnumFlowerColor c : EnumFlowerColor.values()) {
			ItemStack clay = new ItemStack(ModuleCeramic.clay, 1, c.ordinal());
			ItemStack pigment = new ItemStack(ModuleCeramic.pigment, 1, c.ordinal());
			recipeUtil.addShapelessRecipe("clay_" + c.getIdent(), clay, Items.CLAY_BALL, Items.CLAY_BALL, Items.CLAY_BALL, pigment);
			GameRegistry.addSmelting(clay, TileEntityMetadata.getItemStack(ceramic, c.ordinal()), 0.0f);
			ItemStack glass = TileEntityMetadata.getItemStack(stained, c.ordinal());
			glass.setCount(4);

			recipeUtil.addRecipe("mortar_" + c.getIdent(),
				glass,
				" g ",
				"gpg",
				" g ",
				'g', Blocks.GLASS,
				'p', pigment
			);
		}
		ForgeRegistries.RECIPES.register(new PigmentRecipe());
	}
}
