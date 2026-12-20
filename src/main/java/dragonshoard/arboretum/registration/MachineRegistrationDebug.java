
package dragonshoard.arboretum.registration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import net.minecraftforge.fml.loading.FMLPaths;

public final class MachineRegistrationDebug {

    private static final Path LOG_FILE =
            FMLPaths.GAMEDIR.get()
                    .resolve("logs")
                    .resolve("machine-registration-debug.log");

    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private MachineRegistrationDebug() {
    }

    public static synchronized void log(String message) {
        String entry = "[" + LocalDateTime.now().format(TIMESTAMP)
                + "] " + message + System.lineSeparator();

        try {
            Files.createDirectories(LOG_FILE.getParent());

            Files.writeString(
                    LOG_FILE,
                    entry,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.APPEND
            );

        } catch (IOException exception) {
            System.err.println(
                    "[DragonsHoard] Could not write machine registration log: "
                            + exception.getMessage()
            );
        }
    }
}
