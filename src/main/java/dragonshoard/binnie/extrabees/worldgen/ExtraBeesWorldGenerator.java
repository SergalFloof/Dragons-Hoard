package dragonshoard.binnie.extrabees.worldgen;

import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.api.apiculture.hives.HiveManager;

public class ExtraBeesWorldGenerator {

	public void doInit() {
		if (HiveManager.hiveRegistry == null) {
			Log.warning("Can't get hive registry, no hives will be generated in the world");
			return;
		}

		HiveManager.hiveRegistry.registerHive("aqua", BinnieHiveDescription.WATER);
		HiveManager.hiveRegistry.registerHive("marbla", BinnieHiveDescription.MARBLE);
		HiveManager.hiveRegistry.registerHive("saxum", BinnieHiveDescription.ROCK);
		HiveManager.hiveRegistry.registerHive("basalt", BinnieHiveDescription.NETHER);
	}
}
