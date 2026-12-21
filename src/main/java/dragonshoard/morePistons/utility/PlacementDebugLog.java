package com.jiraiyah.morePistons.utility;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

import net.minecraftforge.fml.loading.FMLPaths;

import com.jiraiyah.morePistons.MorePistons;

/**
 * Writes piston placement diagnostics to a dedicated file so the normal
 * Forge log remains uncluttered.
 */
public final class PlacementDebugLog {

    private static final Path LOG_FILE =
            FMLPaths.GAMEDIR.get().resolve("logs").resolve("morepistons-placement.log");

    private PlacementDebugLog() {
    }

    public static synchronized void write(String message) {
        String line = "[" + Instant.now() + "] " + message
                + System.lineSeparator();

        try {
            Files.createDirectories(LOG_FILE.getParent());
            Files.writeString(
                    LOG_FILE,
                    line,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException exception) {
            MorePistons.LOGGER.error(
                    "Could not write piston placement diagnostics to {}",
                    LOG_FILE,
                    exception
            );
        }
    }
}
