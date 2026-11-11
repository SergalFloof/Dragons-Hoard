
package forestry.core.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import forestry.api.modules.ForestryModule;
import forestry.api.modules.IForestryModule;
import forestry.core.config.Constants;
import forestry.modules.ModuleManager;

public class ForestryModEnvWarningCallable {

    private static final String LABEL = Constants.MOD_ID + " ";

    private ForestryModEnvWarningCallable() {
    }

    public static String getDisabledModulesMessage() {
        Set<IForestryModule> configDisabledModules =
                ModuleManager.configDisabledModules;

        if (configDisabledModules.isEmpty()) {
            return "";
        }

        List<String> disabledModuleNames = new ArrayList<>();

        for (IForestryModule module : configDisabledModules) {
            ForestryModule info =
                    module.getClass().getAnnotation(ForestryModule.class);

            if (info != null) {
                disabledModuleNames.add(info.name());
            }
        }

        return "Modules have been disabled in the config: "
                + String.join(", ", disabledModuleNames);
    }

    public static void register() {
        // Crash report information is added through the Forge crash-report
        // extension mechanism rather than registering individual callables.
    }

    public static String getLabel() {
        return LABEL;
    }
}
