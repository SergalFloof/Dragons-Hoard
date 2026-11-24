package dragonshoard.binnie.extrabees.init;

import dragonshoard.binnie.extrabees.blocks.type.EnumHiveType;
import dragonshoard.binnie.extrabees.genetics.ExtraBeeDefinition;
import dragonshoard.binnie.extrabees.modules.ModuleCore;
import dragonshoard.binnie.extrabees.registration.ExtraBeesBlockRegistration;
import dragonshoard.binnie.extrabees.utils.HiveDrop;
import dragonshoard.binnie.extrabees.utils.Utils;
import dragonshoard.binnie.extrabees.utils.config.ConfigurationMain;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.apiculture.genetics.BeeDefinition;

public final class BlockRegister {

	public static void preInitBlocks() {
	    ModuleCore.ectoplasm =
	            ExtraBeesBlockRegistration.ECTOPLASM_BLOCK;

	    ModuleCore.hive =
	            ExtraBeesBlockRegistration.HIVE_BLOCK;
	}

	public static void doInitBlocks() {
		IAlleleBeeSpecies valiantSpecies = Utils.getSpecies(BeeDefinition.VALIANT);
		EnumHiveType.WATER.addDrops(
			new HiveDrop(ExtraBeeDefinition.WATER, 0.80).setIgnobleShare(0.5),
			new HiveDrop(valiantSpecies, 0.03).setIgnobleShare(0.5)
		);
		EnumHiveType.ROCK.addDrops(
			new HiveDrop(ExtraBeeDefinition.ROCK, 0.80).setIgnobleShare(0.5),
			new HiveDrop(valiantSpecies, 0.03).setIgnobleShare(0.5)
		);
		EnumHiveType.NETHER.addDrops(
			new HiveDrop(ExtraBeeDefinition.BASALT, 0.80).setIgnobleShare(0.5),
			new HiveDrop(valiantSpecies, 0.03).setIgnobleShare(0.5)
		);
		EnumHiveType.MARBLE.addDrops(
			new HiveDrop(ExtraBeeDefinition.MARBLE, 0.80).setIgnobleShare(0.5),
			new HiveDrop(valiantSpecies, 0.03).setIgnobleShare(0.5)
		);

		if (!ConfigurationMain.isCanQuarryMineHives()) {
			//BuildCraftAPI.softBlocks.add(ExtraBees.hive);
		}
	}
}
