package dragonshoard.misc.pipes.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import net.minecraft.client.Minecraft;

public final class PipeRenderDebug {

    private static int modelCalls;

    private PipeRenderDebug() {
    }

    public static synchronized void reset() {
        modelCalls = 0;
        try {
            Path logFile = Minecraft.getInstance().gameDirectory.toPath()
                    .resolve("logs").resolve("pipe-render-debug.log");
            Files.createDirectories(logFile.getParent());
            Files.writeString(
                    logFile,
                    "=== Pipe render diagnostic ===" + System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            );
        } catch (IOException exception) {
            // Diagnostics must never interrupt rendering.
        }
    }

    public static synchronized boolean shouldLogModelCall() {
        return modelCalls++ < 60;
    }

    public static synchronized void log(String message) {
        write(message);
    }

    private static void write(String message) {
        try {
            Path logFile = Minecraft.getInstance().gameDirectory.toPath()
                    .resolve("logs").resolve("pipe-render-debug.log");
            Files.createDirectories(logFile.getParent());
            Files.writeString(
                    logFile,
                    message + System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND,
                    StandardOpenOption.WRITE
            );
        } catch (IOException exception) {
            // Diagnostics must never interrupt rendering.
        }
    }
}
