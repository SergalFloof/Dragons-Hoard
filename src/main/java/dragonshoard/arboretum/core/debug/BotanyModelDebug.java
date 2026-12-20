
package dragonshoard.arboretum.core.debug;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import net.minecraftforge.fml.loading.FMLPaths;

public final class BotanyModelDebug {

    private static final Path LOG_FILE =
            FMLPaths.GAMEDIR.get()
                    .resolve("logs")
                    .resolve("botany-model-debug.log");

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private BotanyModelDebug() {
    }
    
    public static synchronized void initialize() {
        try {
            Files.createDirectories(LOG_FILE.getParent());

            Files.writeString(
                    LOG_FILE,
                    "========== BOTANY MODEL DEBUG LOG =========="
                            + System.lineSeparator()
                            + "Started: "
                            + LocalDateTime.now().format(TIME_FORMAT)
                            + System.lineSeparator()
                            + System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    public static synchronized void log(String message) {
        try {
            Files.createDirectories(LOG_FILE.getParent());

            String entry =
                    "[" + LocalDateTime.now().format(TIME_FORMAT)
                    + "] " + message + System.lineSeparator();

            Files.writeString(
                    LOG_FILE,
                    entry,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }
}
