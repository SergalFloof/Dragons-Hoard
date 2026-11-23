package dragonshoard.binnie.extrabees.utils.config;

import com.google.common.base.Preconditions;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

import java.util.LinkedHashSet;
import java.util.Set;

public class ConfigHandler {

    private final ForgeConfigSpec.Builder builder;
    private final Set<IConfigurable> configurables;

    private final String configFileName;

    private ForgeConfigSpec config;
    private boolean registered;

    public ConfigHandler(final String configFileName) {
        this.configFileName =
                Preconditions.checkNotNull(configFileName);

        this.builder = new ForgeConfigSpec.Builder();
        this.configurables = new LinkedHashSet<>();
        this.registered = false;
    }

    public boolean addConfigurable(final IConfigurable configurable) {
        Preconditions.checkState(
                !this.registered,
                "Cannot add configurables after config registration"
        );

        IConfigurable checked =
                Preconditions.checkNotNull(configurable);

        if (!this.configurables.add(checked)) {
            return false;
        }

        checked.configure(this.builder);
        return true;
    }

    public void register() {
        Preconditions.checkState(
                !this.registered,
                "Config has already been registered"
        );

        this.config = this.builder.build();

        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                this.config,
                this.configFileName
        );

        this.registered = true;
    }

    public ForgeConfigSpec getConfig() {
        return this.config;
    }
}