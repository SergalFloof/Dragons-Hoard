package dragonshoard.arboretum.core.utils;

import dragonshoard.arboretum.api.core.ForestryAPI;

public final class ModuleUtils {

    private ModuleUtils() {
    }

    public static boolean isModuleActive(String... moduleIDs) {
        for (String moduleID : moduleIDs) {
            if (!ForestryAPI.moduleManager.isModuleEnabled("forestry", moduleID)) {
                return false;
            }
        }

        return true;
    }
}