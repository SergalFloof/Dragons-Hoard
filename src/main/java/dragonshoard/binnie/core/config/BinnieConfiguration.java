package dragonshoard.binnie.core.config;

import dragonshoard.binnie.core.AbstractMod;
import dragonshoard.binnie.core.BinnieCore;

import net.minecraftforge.common.ForgeConfigSpec;
import java.util.List;

import java.nio.file.Path;

public class BinnieConfiguration {

    public final AbstractMod mod;

    private final String filename;
    private final Path configPath;
    private final ForgeConfigSpec.Builder builder =
            new ForgeConfigSpec.Builder();

    public BinnieConfiguration(final String filename, final AbstractMod mod) {
        this.mod = mod;
        this.filename = filename;
        this.configPath = BinnieCore.getBinnieProxy()
                .getDirectory()
                .toPath()
                .resolve(filename);
    }

    public String getFilename() {
        return filename;
    }

    public Path getConfigPath() {
        return configPath;
    }
    
    public <T> ForgeConfigSpec.ConfigValue<T> define(
            final String category,
            final String key,
            final T defaultValue,
            final List<String> comments
    ) {
        if (!category.isEmpty()) {
            this.builder.push(category);
        }

        this.builder.comment(comments.toArray(new String[0]));

        final ForgeConfigSpec.ConfigValue<T> value =
                this.builder.define(key, defaultValue);

        if (!category.isEmpty()) {
            this.builder.pop();
        }

        return value;
    }
    
    public ForgeConfigSpec.IntValue defineInRange(
            final String category,
            final String key,
            final int defaultValue,
            final int min,
            final int max,
            final List<String> comments
    ) {
        if (!category.isEmpty()) {
            this.builder.push(category);
        }

        this.builder.comment(comments.toArray(new String[0]));

        final ForgeConfigSpec.IntValue value =
                this.builder.defineInRange(key, defaultValue, min, max);

        if (!category.isEmpty()) {
            this.builder.pop();
        }

        return value;
    }
    
    public ForgeConfigSpec.IntValue defineInt(
            final String category,
            final String key,
            final int defaultValue,
            final List<String> comments
    ) {
        if (!category.isEmpty()) {
            this.builder.push(category);
        }

        this.builder.comment(comments.toArray(new String[0]));

        final ForgeConfigSpec.IntValue value =
                this.builder.defineInRange(
                        key,
                        defaultValue,
                        Integer.MIN_VALUE,
                        Integer.MAX_VALUE
                );

        if (!category.isEmpty()) {
            this.builder.pop();
        }

        return value;
    }
    
    public ForgeConfigSpec.DoubleValue defineDouble(
            final String category,
            final String key,
            final double defaultValue,
            final List<String> comments
    ) {
        if (!category.isEmpty()) {
            this.builder.push(category);
        }

        this.builder.comment(comments.toArray(new String[0]));

        final ForgeConfigSpec.DoubleValue value =
                this.builder.defineInRange(
                        key,
                        defaultValue,
                        -Double.MAX_VALUE,
                        Double.MAX_VALUE
                );

        if (!category.isEmpty()) {
            this.builder.pop();
        }

        return value;
    }
}