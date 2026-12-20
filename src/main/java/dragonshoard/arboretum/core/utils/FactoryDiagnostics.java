package dragonshoard.arboretum.core.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import dragonshoard.core.util.Log;
import net.minecraftforge.fml.loading.FMLPaths;

/**
 * Writes temporary factory-machine diagnostics to a dedicated log file.
 */
public final class FactoryDiagnostics {

    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private static final Path LOG_FILE =
            FMLPaths.GAMEDIR.get().resolve("logs").resolve("forestry-factory-diagnostics.log");

    private static boolean initialized;

    private FactoryDiagnostics() {
    }

    public static synchronized void log(String message) {
        String line = "[" + LocalDateTime.now().format(TIMESTAMP) + "] " + message
                + System.lineSeparator();

        try {
            Files.createDirectories(LOG_FILE.getParent());
            if (!initialized) {
                Files.writeString(
                        LOG_FILE,
                        line,
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.WRITE,
                        StandardOpenOption.TRUNCATE_EXISTING
                );
                initialized = true;
            } else {
                Files.writeString(
                        LOG_FILE,
                        line,
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.WRITE,
                        StandardOpenOption.APPEND
                );
            }
        } catch (IOException exception) {
            Log.error("Unable to write Forestry factory diagnostics to " + LOG_FILE, exception);
        }
    }
}
