package dragonshoard.arboretum.core.gui;

import javax.annotation.Nullable;

import dragonshoard.arboretum.apiculture.items.ItemBeeDictionary;
import dragonshoard.arboretum.apiculture.items.ItemHabitatLocator;
import dragonshoard.arboretum.apiculture.items.ItemImprinter;
import dragonshoard.arboretum.apiculture.multiblock.TileAlveary;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyHygroregulator;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearySieve;
import dragonshoard.arboretum.apiculture.tiles.TileApiary;
import dragonshoard.arboretum.apiculture.tiles.TileBeeHouse;
import dragonshoard.arboretum.arboriculture.items.ItemArboristDatabase;
import dragonshoard.arboretum.book.items.ItemForesterBook;
import dragonshoard.arboretum.botany.items.ItemDatabaseBotany;
import dragonshoard.arboretum.climatology.tiles.TileHabitatFormer;
import dragonshoard.arboretum.core.items.ItemAlyzer;
import dragonshoard.arboretum.core.items.ItemSolderingIron;
import dragonshoard.arboretum.core.tiles.TileAnalyzer;
import dragonshoard.arboretum.core.tiles.TileEscritoire;
import dragonshoard.arboretum.core.tiles.TileNaturalistChest;
import dragonshoard.arboretum.cultivation.tiles.TilePlanter;
import dragonshoard.arboretum.database.tiles.TileDatabase;
import dragonshoard.arboretum.energy.tiles.TileEngineBiogas;
import dragonshoard.arboretum.energy.tiles.TileEnginePeat;
import dragonshoard.arboretum.factory.tiles.TileBottler;
import dragonshoard.arboretum.factory.tiles.TileCarpenter;
import dragonshoard.arboretum.factory.tiles.TileCentrifuge;
import dragonshoard.arboretum.factory.tiles.TileFabricator;
import dragonshoard.arboretum.factory.tiles.TileFermenter;
import dragonshoard.arboretum.factory.tiles.TileMoistener;
import dragonshoard.arboretum.factory.tiles.TileRaintank;
import dragonshoard.arboretum.factory.tiles.TileSqueezer;
import dragonshoard.arboretum.factory.tiles.TileStill;
import dragonshoard.arboretum.farming.tiles.TileFarm;
import dragonshoard.arboretum.genetics.item.ItemDatabase;
import dragonshoard.arboretum.lepidopterology.items.ItemMothDatabase;
import dragonshoard.arboretum.sorting.tiles.TileGeneticFilter;
import dragonshoard.arboretum.storage.items.ItemBackpack;
import dragonshoard.arboretum.storage.items.ItemBackpackNaturalist;
import dragonshoard.arboretum.worktable.tiles.TileWorktable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
