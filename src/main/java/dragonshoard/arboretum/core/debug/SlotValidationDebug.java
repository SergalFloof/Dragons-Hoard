package dragonshoard.arboretum.core.debug;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraftforge.fml.loading.FMLPaths;

/**
 * Writes item-slot rejection diagnostics to a separate file so they do not
 * get buried in the normal Minecraft log.
 */
public final class SlotValidationDebug {

    private static final Path LOG_FILE =
            FMLPaths.GAMEDIR.get()
                    .resolve("logs")
                    .resolve("dragonshoard-slot-validation-debug.log");

    private static final Set<String> LOGGED_ENTRIES =
            ConcurrentHashMap.newKeySet();

    private static boolean initialized;

    private SlotValidationDebug() {
    }

    public static synchronized void logRejected(final String details) {
        if (!LOGGED_ENTRIES.add(details)) {
            return;
        }

        try {
            Files.createDirectories(LOG_FILE.getParent());

            if (!initialized) {
                Files.writeString(
                        LOG_FILE,
                        "=== Dragon's Hoard Item Slot Validation Diagnostics ==="
                                + System.lineSeparator()
                                + "Started: " + LocalDateTime.now()
                                + System.lineSeparator()
                                + "Only rejected insertion checks are recorded."
                                + System.lineSeparator()
                                + System.lineSeparator(),
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING,
                        StandardOpenOption.WRITE
                );
                initialized = true;
            }

            Files.writeString(
                    LOG_FILE,
                    LocalDateTime.now() + " | REJECTED | " + details
                            + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException exception) {
            System.err.println(
                    "Dragon's Hoard could not write the slot validation debug log: "
                            + LOG_FILE
            );
            exception.printStackTrace();
        }
    }
}
