
package dragonshoard.core.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Properties;
import java.util.TreeSet;

import dragonshoard.api.core.BCLog;

public abstract class StreamConfigManager {

    private final Properties properties = new Properties() {
        @Override
        public synchronized Enumeration<Object> keys() {
            return Collections.enumeration(new TreeSet<>(keySet()));
        }
    };

    protected final boolean refresh(DetailedConfigOption option, String key) {
        if (properties.getProperty(key) == null) {
            read();
        }

        String value = properties.getProperty(key);

        if (value == null) {
            value = option.defaultValue();
            properties.setProperty(key, value);
            option.cache = value;
            readAndWriteFile();
            return true;
        }

        if (value.equals(option.cache)) {
            return false;
        }

        option.cache = value;
        readAndWriteFile();
        return true;
    }

    protected void readAndWriteFile() {
        read();
        write();
    }

    protected abstract void read();

    protected final void read(InputStream streamIn) {
        if (streamIn == null) {
            return;
        }

        try (Reader reader = new InputStreamReader(
                streamIn,
                StandardCharsets.UTF_8
        )) {
            properties.load(reader);
        } catch (IOException e) {
            BCLog.logger.warn(
                    "Could not read detailed configuration: "
                            + e.getMessage()
            );
        }
    }

    protected abstract void write();

    protected final void write(OutputStream streamOut) {
        if (streamOut == null) {
            return;
        }

        try (Writer writer = new OutputStreamWriter(
                streamOut,
                StandardCharsets.UTF_8
        )) {
            properties.store(writer, comment());
        } catch (IOException e) {
            BCLog.logger.warn(
                    "Could not write detailed configuration: "
                            + e.getMessage()
            );
        }
    }

    protected abstract String comment();
}
