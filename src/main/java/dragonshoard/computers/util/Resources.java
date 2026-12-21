package dragonshoard.computers.util;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.filesystem.IMount;
import dragonshoard.computers.api.filesystem.IWritableMount;
import dragonshoard.computers.core.filesystem.ComboMount;
import dragonshoard.computers.core.filesystem.FileMount;
import dragonshoard.computers.core.filesystem.JarMount;
import dragonshoard.computers.shared.util.IDAssigner;
import net.minecraftforge.fml.loading.FMLPaths;

import net.minecraft.world.level.Level;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class Resources
{
    private Resources()
    {
    }

    public static File getBaseDir()
    {
        return FMLPaths.GAMEDIR.get().toFile();
    }

    public static File getResourcePackDir()
    {
        return new File(getBaseDir(), "resourcepacks");
    }

    public static File getWorldDir(Level world)
    {
        return DragonsComputers.proxy.getWorldDir(world);
    }

    public static int createUniqueNumberedSaveDir(Level world, String parentSubPath)
    {
        return IDAssigner.getNextIDFromDirectory(
            new File(getWorldDir(world), parentSubPath)
        );
    }

    public static IWritableMount createSaveDirMount(Level world, String subPath, long capacity)
    {
        try
        {
            return new FileMount(
                new File(getWorldDir(world), subPath),
                capacity
            );
        }
        catch (Exception e)
        {
            return null;
        }
    }

    public static IMount createResourceMount(Class<?> modClass, String domain, String subPath)
    {
        List<IMount> mounts = new ArrayList<>();
        subPath = "assets/" + domain + "/" + subPath;

        // Mount from debug directory.
        File codeDir = getDebugCodeDir(modClass);

        File subResource = codeDir == null ? null : new File(codeDir, subPath);
        DragonsComputers.log.info(
            "ComputerCraft resource mount: class location={}, debug directory={}, resource path={}, exists={}",
            getCodeSourceLocation(modClass),
            codeDir,
            subResource,
            subResource != null && subResource.exists()
        );

        if (subResource != null && subResource.isDirectory())
        {
            mounts.add(new FileMount(subResource, 0));
            DragonsComputers.log.info("Mounted ROM from development resources: {}", subResource);
        }

        // Mount from the mod JAR.
        File modJar = getContainingJar(modClass);

        if (modJar != null && modJar.isFile())
        {
            try
            {
                mounts.add(new JarMount(modJar, subPath));
            }
            catch (IOException e)
            {
                DragonsComputers.log.warn("Could not mount ComputerCraft resources from {} at {}", modJar, subPath, e);
            }
        }

        // Mount from resource packs.
        File resourcePackDir = getResourcePackDir();

        if (resourcePackDir.exists() && resourcePackDir.isDirectory())
        {
            String[] resourcePacks = resourcePackDir.list();

            if (resourcePacks != null)
            {
                for (String resourcePackName : resourcePacks)
                {
                    try
                    {
                        File resourcePack = new File(resourcePackDir, resourcePackName);

                        if (!resourcePack.isDirectory())
                        {
                            mounts.add(new JarMount(resourcePack, subPath));
                        }
                        else
                        {
                            File resourcePackResource = new File(resourcePack, subPath);

                            if (resourcePackResource.exists())
                            {
                                mounts.add(new FileMount(resourcePackResource, 0));
                            }
                        }
                    }
                    catch (IOException ignored)
                    {
                    }
                }
            }
        }

        if (mounts.size() >= 2)
        {
            return new ComboMount(mounts.toArray(new IMount[0]));
        }

        if (mounts.size() == 1)
        {
            return mounts.get(0);
        }

        DragonsComputers.log.error(
            "Failed to create ComputerCraft resource mount: domain={}, path={}, code source={}, debug directory={}, jar={}, mounts={}",
            domain,
            subPath,
            getCodeSourceLocation(modClass),
            codeDir,
            modJar,
            mounts.size()
        );
        return null;
    }

    public static InputStream getResourceFile(Class<?> modClass, String domain, String subPath)
    {
        subPath = "assets/" + domain + "/" + subPath;

        // Search resource packs first.
        File resourcePackDir = getResourcePackDir();

        if (resourcePackDir.exists() && resourcePackDir.isDirectory())
        {
            String[] resourcePacks = resourcePackDir.list();

            if (resourcePacks != null)
            {
                for (String resourcePackPath : resourcePacks)
                {
                    File resourcePack = new File(resourcePackDir, resourcePackPath);

                    if (resourcePack.isDirectory())
                    {
                        File subResource = new File(resourcePack, subPath);

                        if (subResource.exists() && subResource.isFile())
                        {
                            try
                            {
                                return new FileInputStream(subResource);
                            }
                            catch (FileNotFoundException ignored)
                            {
                            }
                        }
                    }
                    else
                    {
                        ZipFile zipFile = null;

                        try
                        {
                            zipFile = new ZipFile(resourcePack);
                            ZipEntry entry = zipFile.getEntry(subPath);

                            if (entry != null)
                            {
                                ZipFile finalZipFile = zipFile;

                                return new FilterInputStream(finalZipFile.getInputStream(entry))
                                {
                                    @Override
                                    public void close() throws IOException
                                    {
                                        try
                                        {
                                            super.close();
                                        }
                                        finally
                                        {
                                            finalZipFile.close();
                                        }
                                    }
                                };
                            }

                            zipFile.close();
                        }
                        catch (IOException ignored)
                        {
                            if (zipFile != null)
                            {
                                try
                                {
                                    zipFile.close();
                                }
                                catch (IOException ignoredClose)
                                {
                                }
                            }
                        }
                    }
                }
            }
        }

        // Search the debug directory.
        File codeDir = getDebugCodeDir(modClass);

        if (codeDir != null)
        {
            File subResource = new File(codeDir, subPath);

            if (subResource.exists() && subResource.isFile())
            {
                try
                {
                    return new FileInputStream(subResource);
                }
                catch (FileNotFoundException ignored)
                {
                }
            }
        }

        // Fall back to the class loader.
        return modClass.getClassLoader().getResourceAsStream(subPath);
    }

    private static String getCodeSourceLocation(Class<?> modClass)
    {
        try
        {
            URL location = modClass.getProtectionDomain().getCodeSource().getLocation();
            return location == null ? "<no code source>" : location.toExternalForm();
        }
        catch (NullPointerException | SecurityException e)
        {
            return "<unavailable: " + e.getClass().getSimpleName() + ">";
        }
    }

    private static File getContainingJar(Class<?> modClass)
    {
        try
        {
            URL location = modClass.getProtectionDomain()
                .getCodeSource()
                .getLocation();

            return getCodeSourceFile(location);
        }
        catch (NullPointerException | SecurityException e)
        {
            return null;
        }
    }

    /**
     * Resolve both ordinary file: code sources and ModLauncher union: code
     * sources. In Forge development, the latter commonly looks like
     * union:/.../build/classes/java/main/%23196!/.
     */
    private static File getCodeSourceFile(URL location)
    {
        if (location == null)
        {
            return null;
        }

        try
        {
            if ("file".equalsIgnoreCase(location.getProtocol()))
            {
                return new File(location.toURI());
            }

            if ("union".equalsIgnoreCase(location.getProtocol()))
            {
                String path = location.toExternalForm().substring("union:".length());
                int separator = path.indexOf('!');
                if (separator >= 0)
                {
                    path = path.substring(0, separator);
                }

                path = URLDecoder.decode(path.replace("+", "%2B"), StandardCharsets.UTF_8);

                // Windows file paths in union URLs have a leading slash
                // before the drive letter, unlike File's native path form.
                if (path.length() >= 3 && path.charAt(0) == '/'
                    && Character.isLetter(path.charAt(1)) && path.charAt(2) == ':')
                {
                    path = path.substring(1);
                }

                return new File(path);
            }
        }
        catch (URISyntaxException | IllegalArgumentException e)
        {
            DragonsComputers.log.warn("Could not resolve code source location {}", location, e);
        }

        return null;
    }

    private static File getDebugCodeDir(Class<?> modClass)
    {
        try
        {
            URL location = modClass.getProtectionDomain()
                .getCodeSource()
                .getLocation();

            File codeLocation = getCodeSourceFile(location);
            if (codeLocation == null)
            {
                DragonsComputers.log.warn("Unsupported ComputerCraft code source URL: {}", location);
                return null;
            }

            // Development class output and resource output are often in
            // different directories. Walk upward from the class location and
            // look for the standard Gradle and Eclipse resource directories.
            File current = codeLocation;
            while (current != null)
            {
                File directResources = new File(current, "assets");
                if (directResources.isDirectory())
                {
                    return current;
                }

                File gradleResources = new File(current, "resources/main");
                if (new File(gradleResources, "assets").isDirectory())
                {
                    return gradleResources;
                }

                File sourceResources = new File(current, "src/main/resources");
                if (new File(sourceResources, "assets").isDirectory())
                {
                    return sourceResources;
                }

                current = current.getParentFile();
            }

            return null;
        }
        catch (NullPointerException | SecurityException e)
        {
            DragonsComputers.log.warn("Could not locate ComputerCraft development resources", e);
            return null;
        }
    }
}