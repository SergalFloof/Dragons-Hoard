package dragonshoard.binnie.extrabees.init;

import dragonshoard.binnie.extrabees.ExtraBees;
import dragonshoard.binnie.extrabees.items.ItemBeeDictionary;
import dragonshoard.binnie.extrabees.items.ItemBeeHive;
import dragonshoard.binnie.extrabees.items.ItemHoneyComb;
import dragonshoard.binnie.extrabees.items.ItemHoneyCrystal;
import dragonshoard.binnie.extrabees.items.ItemHoneyDrop;
import dragonshoard.binnie.extrabees.items.ItemMiscProduct;
import dragonshoard.binnie.extrabees.items.ItemPropolis;
import dragonshoard.binnie.extrabees.items.types.EnumHoneyComb;
import dragonshoard.binnie.extrabees.items.types.ExtraBeeItems;
import dragonshoard.binnie.extrabees.modules.ModuleCore;
import dragonshoard.forestry.api.core.Tabs;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.oredict.OreDictionary;

public final class ItemRegister {

	public static void preInitItems() {
		ModuleCore.honeyCrystal = new ItemHoneyCrystal();
		ExtraBees.proxy.registerItem(ModuleCore.honeyCrystal);
		ModuleCore.honeyDrop = new ItemHoneyDrop();
		ExtraBees.proxy.registerItem(ModuleCore.honeyDrop);
		ModuleCore.comb = new ItemHoneyComb();
		ExtraBees.proxy.registerItem(ModuleCore.comb);
		ModuleCore.propolis = new ItemPropolis();
		ExtraBees.proxy.registerItem(ModuleCore.propolis);
		for (EnumHoneyComb comb : EnumHoneyComb.values()) {
			if (comb.isActive()) {
				ExtraBees.proxy.registerModel(ModuleCore.comb, comb.ordinal());
			}
		}

		ItemBeeHive itemBeeHive = new ItemBeeHive(ModuleCore.hive);
		ItemBlock ectoplasm = new ItemBlock(ModuleCore.ectoplasm);
		ectoplasm.setRegistryName(ModuleCore.ectoplasm.getRegistryName());
		ItemMiscProduct itemMisc = ModuleCore.itemMisc = new ItemMiscProduct(Tabs.tabApiculture, ExtraBeeItems.values());
		ModuleCore.dictionaryBees = new ItemBeeDictionary();

		ExtraBees.proxy.registerItem(ectoplasm);
		ExtraBees.proxy.registerModel(ectoplasm, 0);
		ExtraBees.proxy.registerItem(itemBeeHive);
		ExtraBees.proxy.registerItem(itemMisc);
		ExtraBees.proxy.registerItem(ModuleCore.dictionaryBees);

		OreDictionary.registerOre("ingotIron", Items.IRON_INGOT);
		OreDictionary.registerOre("ingotGold", Items.GOLD_INGOT);
		OreDictionary.registerOre("gemDiamond", Items.DIAMOND);

		OreDictionary.registerOre("dyeRed", ExtraBeeItems.RED_DYE.get(1));
		OreDictionary.registerOre("dyeYellow", ExtraBeeItems.YELLOW_DYE.get(1));
		OreDictionary.registerOre("dyeBlue", ExtraBeeItems.BLUE_DYE.get(1));
		OreDictionary.registerOre("dyeGreen", ExtraBeeItems.GREEN_DYE.get(1));
		OreDictionary.registerOre("dyeBlack", ExtraBeeItems.BLACK_DYE.get(1));
		OreDictionary.registerOre("dyeWhite", ExtraBeeItems.WHITE_DYE.get(1));
		OreDictionary.registerOre("dyeBrown", ExtraBeeItems.BROWN_DYE.get(1));

		OreDictionary.registerOre("binnie_database", ModuleCore.dictionaryBees);
	}
}
