package dragonshoard.misc.tank.debug;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

import net.minecraftforge.fml.loading.FMLPaths;

/**
 * Temporary tank diagnostics written separately from latest.log.
 */
public final class TankDebug {

    private static final Path LOG_FILE =
            FMLPaths.GAMEDIR.get().resolve("logs").resolve("tank-debug.log");

    private TankDebug() {
    }

    public static synchronized void log(String message) {
        try {
            Files.createDirectories(LOG_FILE.getParent());
            Files.writeString(
                    LOG_FILE,
                    "[" + LocalDateTime.now() + "] " + message
                            + System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND,
                    StandardOpenOption.WRITE
            );
        } catch (IOException exception) {
            // Debug logging must never interrupt tank operation.
        }
    }
}