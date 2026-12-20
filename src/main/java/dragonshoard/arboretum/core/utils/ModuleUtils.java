package dragonshoard.arboretum.core.utils;

import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.core.config.Constants;

public final class ModuleUtils {

    private ModuleUtils() {
    }

    public static boolean isModuleActive(String... moduleIDs) {
        for (String moduleID : moduleIDs) {
            if (!ForestryAPI.moduleManager.isModuleEnabled(Constants.ASSETS, moduleID)) {
                return false;
            }
        }

        return true;
    }
}