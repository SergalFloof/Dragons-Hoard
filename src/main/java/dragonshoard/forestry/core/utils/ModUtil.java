package dragonshoard.forestry.core.utils;

import javax.annotation.Nullable;

import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.VersionRange;

import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;

public abstract class ModUtil {

    public static boolean isModLoaded(String modname) {
        return ModList.get().isLoaded(modname);
    }

    public static boolean isModLoaded(
            String modname,
            @Nullable String versionRangeString) {

        if (!isModLoaded(modname)) {
            return false;
        }

        if (versionRangeString == null) {
            return true;
        }

        ModContainer mod = ModList.get()
                .getModContainerById(modname)
                .orElse(null);

        if (mod == null) {
            return false;
        }

        String version = mod.getModInfo().getVersion().toString();

        try {
            VersionRange versionRange =
                    VersionRange.createFromVersionSpec(versionRangeString);

            ArtifactVersion modVersion =
                    new DefaultArtifactVersion(version);

            return versionRange.containsVersion(modVersion);
        } catch (Exception e) {
            Log.warning("Invalid version range '{}' for mod '{}'.",
                    versionRangeString, modname);
            return false;
        }
    }

    /**
     * Checks whether a package is available.
     *
     * @param apiName package name to check.
     */
    public static boolean isAPILoaded(String apiName) {
        return isAPILoaded(apiName, null);
    }

    /**
     * Checks whether a package is available within a specific version range.
     *
     * The version is obtained from the package's implementation metadata.
     * Packages without version metadata cannot satisfy a version constraint.
     *
     * @param apiName package name to check.
     * @param versionRangeString Maven version range.
     */
    public static boolean isAPILoaded(
            String apiName,
            @Nullable String versionRangeString) {

        Package apiPackage = Package.getPackage(apiName);

        if (apiPackage == null) {
            return false;
        }

        if (versionRangeString == null) {
            return true;
        }

        String apiVersion = apiPackage.getImplementationVersion();

        if (apiVersion == null || apiVersion.isEmpty()) {
            return false;
        }

        try {
            VersionRange versionRange =
                    VersionRange.createFromVersionSpec(versionRangeString);

            ArtifactVersion givenVersion =
                    new DefaultArtifactVersion(apiVersion);

            return versionRange.containsVersion(givenVersion);
        } catch (Exception e) {
            Log.warning("Invalid version range '{}' for API '{}'.",
                    versionRangeString, apiName);
            return false;
        }
    }
}
