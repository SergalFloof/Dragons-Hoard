
package dragonshoard.music.datagen;

import com.mojang.logging.LogUtils;

import net.minecraftforge.fml.loading.FMLPaths;

import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class DiscManager {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final Path GAME_DIRECTORY = FMLPaths.GAMEDIR.get();

    private static final Path LOCAL_DIRECTORY =
            GAME_DIRECTORY.resolve("CMD files");

    private static final Path MODS_DIRECTORY =
            GAME_DIRECTORY.resolve("mods").resolve("CMD files");

    private DiscManager() {
    }

    public static List<DiscDefinition> loadDefinitions() throws IOException {
        Files.createDirectories(LOCAL_DIRECTORY);
        Files.createDirectories(MODS_DIRECTORY);

        List<DiscDefinition> definitions = new ArrayList<>();
        Set<String> loadedNames = new HashSet<>();

        loadDirectory(LOCAL_DIRECTORY, false, definitions, loadedNames);
        loadDirectory(MODS_DIRECTORY, true, definitions, loadedNames);

        LOGGER.info("Loaded {} custom disc definitions.", definitions.size());

        return definitions;
    }

    private static void loadDirectory(
            Path directory,
            boolean fromModsDirectory,
            List<DiscDefinition> definitions,
            Set<String> loadedNames
    ) throws IOException {

        File[] files = directory.toFile().listFiles();

        if (files == null) {
            return;
        }

        java.util.Arrays.sort(
                files,
                Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER)
        );

        for (File file : files) {
            if (!file.isFile()
                    || !file.getName().toLowerCase().endsWith(".txt")) {
                continue;
            }

            String filename = file.getName();
            String discName = filename.substring(0, filename.length() - 4);

            if (!loadedNames.add(discName)) {
                LOGGER.warn(
                        "Ignoring duplicate disc definition '{}' in {}.",
                        discName,
                        directory
                );
                continue;
            }

            List<String> lines = Files.readAllLines(file.toPath());

            definitions.add(new DiscDefinition(
                    discName,
                    directory.resolve(filename),
                    fromModsDirectory,
                    lines
            ));

            LOGGER.debug("Found custom disc definition '{}'.", discName);
        }
    }

    public static final class DiscDefinition {

        private final String name;
        private final Path configPath;
        private final boolean fromModsDirectory;
        private final List<String> configLines;

        public DiscDefinition(
                String name,
                Path configPath,
                boolean fromModsDirectory,
                List<String> configLines
        ) {
            this.name = name;
            this.configPath = configPath;
            this.fromModsDirectory = fromModsDirectory;
            this.configLines = List.copyOf(configLines);
        }

        public String getName() {
            return name;
        }

        public Path getConfigPath() {
            return configPath;
        }

        public boolean isFromModsDirectory() {
            return fromModsDirectory;
        }

        public List<String> getConfigLines() {
            return configLines;
        }
    }
}