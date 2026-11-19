package dragonshoard.binnie.core.util;

import dragonshoard.forestry.api.core.ForestryAPI;

public class ModuleUtils {
	public static boolean isModuleActive(String... moduleIDs) {
		for (String moduleID : moduleIDs) {
			if (!ForestryAPI.moduleManager.isModuleEnabled("forestry", moduleID)) {
				return false;
			}
		}
		return true;
	}
}
