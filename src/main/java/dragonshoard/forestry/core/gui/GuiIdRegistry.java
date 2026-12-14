package dragonshoard.forestry.core.gui;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dragonshoard.forestry.apiculture.items.ItemHabitatLocator;
import dragonshoard.forestry.apiculture.items.ItemBeeDictionary;
import dragonshoard.forestry.apiculture.items.ItemImprinter;
import dragonshoard.forestry.apiculture.multiblock.TileAlveary;
import dragonshoard.forestry.apiculture.multiblock.TileAlvearyHygroregulator;
import dragonshoard.forestry.apiculture.multiblock.TileAlvearySieve;
import dragonshoard.forestry.apiculture.tiles.TileApiary;
import dragonshoard.forestry.apiculture.tiles.TileBeeHouse;
import dragonshoard.forestry.arboriculture.items.ItemArboristDatabase;
import dragonshoard.forestry.genetics.item.ItemDatabase;
import dragonshoard.forestry.botany.items.ItemDatabaseBotany;
import dragonshoard.forestry.lepidopterology.items.ItemMothDatabase;
import dragonshoard.forestry.book.items.ItemForesterBook;
import dragonshoard.forestry.climatology.tiles.TileHabitatFormer;
import dragonshoard.forestry.core.items.ItemAlyzer;
import dragonshoard.forestry.core.items.ItemSolderingIron;
import dragonshoard.forestry.core.tiles.TileAnalyzer;
import dragonshoard.forestry.core.tiles.TileEscritoire;
import dragonshoard.forestry.core.tiles.TileNaturalistChest;
import dragonshoard.forestry.cultivation.tiles.TilePlanter;
import dragonshoard.forestry.database.tiles.TileDatabase;
import dragonshoard.forestry.energy.tiles.TileEngineBiogas;
import dragonshoard.forestry.energy.tiles.TileEnginePeat;
import dragonshoard.forestry.factory.tiles.TileBottler;
import dragonshoard.forestry.factory.tiles.TileCarpenter;
import dragonshoard.forestry.factory.tiles.TileCentrifuge;
import dragonshoard.forestry.factory.tiles.TileFabricator;
import dragonshoard.forestry.factory.tiles.TileFermenter;
import dragonshoard.forestry.factory.tiles.TileMoistener;
import dragonshoard.forestry.factory.tiles.TileRaintank;
import dragonshoard.forestry.factory.tiles.TileSqueezer;
import dragonshoard.forestry.factory.tiles.TileStill;
import dragonshoard.forestry.farming.tiles.TileFarm;
import dragonshoard.forestry.sorting.tiles.TileGeneticFilter;
import dragonshoard.forestry.storage.items.ItemBackpack;
import dragonshoard.forestry.storage.items.ItemBackpackNaturalist;
import dragonshoard.forestry.worktable.tiles.TileWorktable;

public class GuiIdRegistry {
	private static final Map<Class<? extends IGuiHandlerForestry>, GuiId> classMap = new HashMap<>();
	private static final Map<Integer, GuiId> idMap = new HashMap<>();
	private static int nextId = 0;

	static {
		registerGuiHandlers(GuiType.Tile, Arrays.asList(
			//Apiculture Module
			TileAlveary.class,
			TileAlvearyHygroregulator.class,
			TileAlvearySieve.class,
			TileApiary.class,
			TileBeeHouse.class,

			//Core Module
			TileAnalyzer.class,
			TileEscritoire.class,
			TileNaturalistChest.class,

			//Worktable Module
			TileWorktable.class,

			//Database Module
			TileDatabase.class,

			//Factory Module
			TileBottler.class,
			TileCarpenter.class,
			TileCentrifuge.class,
			TileFabricator.class,
			TileFermenter.class,
			TileMoistener.class,
			TileSqueezer.class,
			TileStill.class,
			TileRaintank.class,

			//Farm Module
			TileFarm.class,

			//Climatology
			TileHabitatFormer.class,

			//Sorting Module
			TileGeneticFilter.class,

			//Cultivation Module
			TilePlanter.class,

			//Power Module
			TileEngineBiogas.class,
			TileEnginePeat.class

		));

		registerGuiHandlers(GuiType.Item, Arrays.asList(
			    ItemBackpack.class,
			    ItemBackpackNaturalist.class,
			    ItemAlyzer.class,
			    ItemHabitatLocator.class,
			    ItemImprinter.class,
			    ItemSolderingIron.class,
			    ItemForesterBook.class,
			    ItemArboristDatabase.class,
			    ItemDatabase.class,
			    ItemDatabaseBotany.class,
			    ItemMothDatabase.class
			));

		
	}

	private static void registerGuiHandlers(GuiType guiType, List<Class<? extends IGuiHandlerForestry>> guiHandlerClasses) {
		for (Class<? extends IGuiHandlerForestry> tileGuiHandlerClass : guiHandlerClasses) {
			GuiId guiId = new GuiId(nextId++, guiType, tileGuiHandlerClass);
			classMap.put(tileGuiHandlerClass, guiId);
			idMap.put(guiId.getId(), guiId);
		}
	}

	public static GuiId getGuiIdForGuiHandler(IGuiHandlerForestry guiHandler) {
		Class<? extends IGuiHandlerForestry> guiHandlerClass = guiHandler.getClass();
		GuiId guiId = classMap.get(guiHandlerClass);
		if (guiId == null) {
			for (Map.Entry<Class<? extends IGuiHandlerForestry>, GuiId> classGuiIdEntry : classMap.entrySet()) {
				if (classGuiIdEntry.getKey().isAssignableFrom(guiHandlerClass)) {
					guiId = classGuiIdEntry.getValue();
					break;
				}
			}
		}
		if (guiId == null) {
			throw new IllegalStateException("No gui ID for gui handler: " + guiHandler);
		}
		return guiId;
	}

	@Nullable
	public static GuiId getGuiId(int id) {
		return idMap.get(id);
	}
}
