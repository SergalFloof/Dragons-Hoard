package dragonshoard.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.annotation.Nullable;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

public enum BCModules implements IBuildCraftMod {

    LIB,
    CORE,
    BUILDERS,
    ENERGY,
    FACTORY,
    ROBOTICS,
    SILICON,
    TRANSPORT,
    COMPAT;

    public static final BCModules[] VALUES = values();

    private static boolean hasChecked;
    private static BCModules[] loadedModules;
    private static BCModules[] missingModules;

    public final String lowerCaseName;
    public final String camelCaseName;

    private final String modId;
    private boolean loaded;

    BCModules() {
        this.lowerCaseName = name().toLowerCase(Locale.ROOT);
        this.camelCaseName = name().charAt(0) + this.lowerCaseName.substring(1);
        this.modId = "buildcraft" + this.lowerCaseName;
    }

    private static void checkLoadStatus() {
        if (!hasChecked) {
            load0();
        }
    }

    private static synchronized void load0() {
        if (hasChecked) {
            return;
        }

        List<BCModules> found = new ArrayList<>();
        List<BCModules> missing = new ArrayList<>();

        for (BCModules module : VALUES) {
            module.loaded = ModList.get().isLoaded(module.modId);

            if (module.loaded) {
                found.add(module);
            } else {
                missing.add(module);
            }
        }

        loadedModules = found.toArray(new BCModules[0]);
        missingModules = missing.toArray(new BCModules[0]);

        hasChecked = true;
    }

    @Nullable
    public static BCModules getBcMod(String testModId) {
        for (BCModules mod : VALUES) {
            if (mod.modId.equals(testModId)) {
                return mod;
            }
        }

        return null;
    }

    public static boolean isBcMod(String testModId) {
        return getBcMod(testModId) != null;
    }

    public static BCModules[] getLoadedModules() {
        checkLoadStatus();
        return loadedModules;
    }

    public static BCModules[] getMissingModules() {
        checkLoadStatus();
        return missingModules;
    }

    @Override
    public String getModId() {
        return this.modId;
    }

    public boolean isLoaded() {
        checkLoadStatus();
        return this.loaded;
    }

    public ResourceLocation createLocation(String path) {
        return new ResourceLocation(getModId(), path);
    }

    public ModelResourceLocation createModelLocation(String path, String variant) {
        return new ModelResourceLocation(
                createLocation(path),
                variant
        );
    }

    public ModelResourceLocation createModelLocation(String pathAndVariant) {
        int separator = pathAndVariant.indexOf('#');

        if (separator < 0) {
            throw new IllegalArgumentException(
                    "Model location must contain a variant separator '#': " + pathAndVariant
            );
        }

        String path = pathAndVariant.substring(0, separator);
        String variant = pathAndVariant.substring(separator + 1);

        return createModelLocation(path, variant);
    }
}