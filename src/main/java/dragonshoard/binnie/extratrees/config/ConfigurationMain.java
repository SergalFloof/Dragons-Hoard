
package dragonshoard.binnie.extratrees.config;

import dragonshoard.forestry.core.modules.IConfigHandler;
import dragonshoard.forestry.core.modules.ModuleContainer;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

public class ConfigurationMain implements IConfigHandler {

    private static final String CONFIG_FILE =
            "forestry/extratrees/main.toml";

    public static boolean alterLemon = true;
    public static boolean hopeField = true;

    private final ForgeConfigSpec configSpec;

    private final ForgeConfigSpec.BooleanValue alterLemonValue;
    private final ForgeConfigSpec.BooleanValue hopeFieldValue;

    public ConfigurationMain(ModuleContainer container) {
        ForgeConfigSpec.Builder builder =
                new ForgeConfigSpec.Builder();

        builder.push("general");

        hopeFieldValue = builder
                .comment("Adds a hope field to village generation.")
                .define("village.hopeField", true);

        alterLemonValue = builder
                .comment("Uses reflection to convert the Forestry lemon tree to the Citrus family.")
                .define("lemon.citrus.family", true);

        builder.pop();

        configSpec = builder.build();

        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                configSpec,
                CONFIG_FILE
        );
    }

    @Override
    public void loadConfig() {
        hopeField = hopeFieldValue.get();
        alterLemon = alterLemonValue.get();
    }
    
    public boolean isConfig(ModConfig config) {
        return config.getSpec() == this.configSpec;
    }
}
