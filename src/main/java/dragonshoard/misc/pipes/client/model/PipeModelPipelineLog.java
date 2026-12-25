package dragonshoard.misc.pipes.client.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.api.pipes.core.PipeFaceTex;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public final class PipeModelPipelineLog {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AtomicLong NEXT_TRACE = new AtomicLong();
    private static final Set<String> LOGGED_ONCE = ConcurrentHashMap.newKeySet();
    private static final ThreadLocal<Long> CURRENT_TRACE = new ThreadLocal<>();
    private static final Object FILE_LOCK = new Object();

    private static Path logFile;

    private PipeModelPipelineLog() {
    }

    public static long begin(String stage, String details) {
        long trace = NEXT_TRACE.incrementAndGet();
        CURRENT_TRACE.set(trace);
        log(trace, stage, details);
        return trace;
    }

    public static long beginOnce(String key, String stage, String details) {
        if (!LOGGED_ONCE.add(key)) {
            return 0L;
        }
        return begin(stage, details);
    }

    public static void logOnce(String key, String stage, String details) {
        if (LOGGED_ONCE.add(key)) {
            log(0L, stage, details);
        }
    }

    public static void logCurrent(String stage, String details) {
        Long trace = CURRENT_TRACE.get();
        log(trace == null ? 0L : trace, stage, details);
    }

    public static void log(long trace, String stage, String details) {
        if (trace == 0L
                && !LOGGED_ONCE.add("unscoped:" + stage + ":" + details)) {
            return;
        }

        String line = "[" + Instant.now() + "][PIPE-MODEL]["
                + (trace == 0L ? "UNSCOPED" : trace) + "]["
                + stage + "] " + details;
        writeToFile(line);
    }

    private static void writeToFile(String line) {
        synchronized (FILE_LOCK) {
            try {
                if (logFile == null) {
                    Path logsDirectory = Minecraft.getInstance().gameDirectory.toPath()
                            .resolve("logs");
                    Files.createDirectories(logsDirectory);
                    logFile = logsDirectory.resolve("pipe-model-debug.log");
                }

                Files.writeString(logFile, line + System.lineSeparator(),
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.WRITE,
                        StandardOpenOption.APPEND);
            } catch (IOException | RuntimeException exception) {
                LOGGER.error("Could not write pipe model diagnostics to logs/pipe-model-debug.log",
                        exception);
            }
        }
    }

    public static void end(long trace, String stage, String details) {
        log(trace, stage, details);
        Long current = CURRENT_TRACE.get();
        if (current != null && current == trace) {
            CURRENT_TRACE.remove();
        }
    }

    public static String describe(PipeDefinition definition) {
        if (definition == null) {
            return "definition=null";
        }
        return "id=" + definition.identifier
                + ", flow=" + definition.flowType
                + ", textures=" + java.util.Arrays.toString(definition.textures)
                + ", top=" + describe(definition.itemModelTop)
                + ", center=" + describe(definition.itemModelCenter)
                + ", bottom=" + describe(definition.itemModelBottom)
                + ", canBeColoured=" + definition.canBeColoured
                + ", colourType=" + definition.getColourType();
    }

    public static String describe(PipeFaceTex face) {
        if (face == null) {
            return "null";
        }
        StringBuilder value = new StringBuilder("textures=[");
        for (int i = 0; i < face.getCount(); i++) {
            if (i > 0) value.append(',');
            value.append(face.getTexture(i)).append("/colour=")
                    .append(face.getColour(i));
        }
        return value.append(']').toString();
    }

    public static String describe(ResourceLocation location) {
        return location == null ? "null" : location.toString();
    }
}
