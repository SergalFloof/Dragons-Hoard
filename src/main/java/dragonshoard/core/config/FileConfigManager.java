
package dragonshoard.core.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;

import dragonshoard.api.core.BCLog;

public class FileConfigManager extends StreamConfigManager {

    private final String comment;
    private File file;

    public FileConfigManager(String comment) {
        this.comment = comment;
    }

    public void setConfigFile(File file) {
        this.file = file;
        read();
    }

    @Override
    protected void read() {
        if (file == null) {
            return;
        }

        try {
            File parent = file.getParentFile();

            if (parent != null) {
                Files.createDirectories(parent.toPath());
            }

            if (!file.exists()) {
                exportDefault();
            }

            try (FileInputStream in = new FileInputStream(file)) {
                read(in);
            }
        } catch (FileNotFoundException e) {
            BCLog.logger.warn(
                    "Could not open detailed configuration file: "
                            + file.getAbsolutePath()
            );
        } catch (IOException e) {
            BCLog.logger.warn(
                    "Could not read detailed configuration file: "
                            + e.getMessage()
            );
        }
    }

    public void exportDefault() {
        if (file == null) {
            return;
        }

        try {
            File parent = file.getParentFile();

            if (parent != null) {
                Files.createDirectories(parent.toPath());
            }

            if (!file.exists()) {
                Files.createFile(file.toPath());
            }
        } catch (IOException e) {
            BCLog.logger.warn(
                    "Could not create detailed configuration file: "
                            + e.getMessage()
            );
        }
    }

    @Override
    protected void write() {
        if (file == null) {
            return;
        }

        try {
            File parent = file.getParentFile();

            if (parent != null) {
                Files.createDirectories(parent.toPath());
            }

            try (FileOutputStream out = new FileOutputStream(file)) {
                write(out);
            }
        } catch (FileNotFoundException e) {
            BCLog.logger.warn(
                    "Could not open detailed configuration for writing: "
                            + file.getAbsolutePath()
            );
        } catch (IOException e) {
            BCLog.logger.warn(
                    "Could not write detailed configuration: "
                            + e.getMessage()
            );
        }
    }

    @Override
    protected String comment() {
        return comment;
    }
}
