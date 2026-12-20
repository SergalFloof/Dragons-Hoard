package dragonshoard.computers.shared.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

/**
 * Temporary, dedicated input diagnostics.
 *
 * Writes to logs/computercraft-input-debug.log in the game/server run directory,
 * keeping keyboard diagnostics separate from latest.log.
 */
public final class InputDebugLog
{
    private static final Object LOCK = new Object();
    private static final Path LOG_FILE = Path.of(
        System.getProperty("user.dir"),
        "logs",
        "computercraft-input-debug.log"
    );

    private InputDebugLog()
    {
    }

    public static void log(String message)
    {
        String line = LocalDateTime.now() + " [INPUT-DEBUG] " + message
            + System.lineSeparator();

        synchronized (LOCK)
        {
            try
            {
                Files.createDirectories(LOG_FILE.getParent());
                Files.writeString(
                    LOG_FILE,
                    line,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.APPEND
                );
            }
            catch (IOException exception)
            {
                System.err.println(
                    "[ComputerCraft] Could not write input diagnostics: "
                        + exception.getMessage()
                );
            }
        }
    }
}
