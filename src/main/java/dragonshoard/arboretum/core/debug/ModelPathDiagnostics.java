
package dragonshoard.arboretum.core.debug;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;

public final class ModelPathDiagnostics {

    private static final Path LOG_FILE = FMLPaths.GAMEDIR.get()
            .resolve("logs")
            .resolve("forestry-model-paths.log");

    private static boolean started = false;

    private ModelPathDiagnostics() {
    }

    public static synchronized void start() {
        if (started) {
            return;
        }

        try {
            Files.createDirectories(LOG_FILE.getParent());

            Files.writeString(
                    LOG_FILE,
                    "=== Forestry Model and Texture Diagnostics ===\n"
                    + "Started: " + LocalDateTime.now() + "\n"
                    + "Each entry reports the requested resource path "
                    + "and whether Minecraft can find it.\n\n",
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            );

            started = true;
        } catch (IOException exception) {
            System.err.println("Forestry diagnostics: Could not create log file.");
            exception.printStackTrace();
        }
    }

    public static synchronized void logResource(
            String category,
            ResourceLocation location) {

        start();

        String result = "NOT CHECKED";

        try {
            boolean found = Minecraft.getInstance()
                    .getResourceManager()
                    .getResource(location)
                    .isPresent();

            result = found ? "FOUND" : "MISSING";
        } catch (Exception exception) {
            result = "CHECK FAILED: " + exception.getClass().getSimpleName();
        }

        write(category + " [" + result + "] " + location);
    }

    public static void logModel(ResourceLocation modelLocation) {
        ResourceLocation fileLocation = new ResourceLocation(
                modelLocation.getNamespace(),
                "models/" + modelLocation.getPath() + ".json"
        );

        logResource("MODEL", fileLocation);
    }

    public static void logSprite(ResourceLocation spriteLocation) {
        write("SPRITE ID [REQUESTED] " + spriteLocation);

        ResourceLocation textureLocation = new ResourceLocation(
                spriteLocation.getNamespace(),
                "textures/" + spriteLocation.getPath() + ".png"
        );

        logResource("TEXTURE FILE", textureLocation);
    }
    
    public static void logMessage(String message) {
        write(message);
    }

    private static synchronized void write(String message) {
        start();

        if (!started) {
            return;
        }

        try {
            Files.writeString(
                    LOG_FILE,
                    LocalDateTime.now() + " | " + message + "\n",
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException exception) {
            System.err.println("Forestry diagnostics: Could not write log entry.");
            exception.printStackTrace();
        }
    }
}
