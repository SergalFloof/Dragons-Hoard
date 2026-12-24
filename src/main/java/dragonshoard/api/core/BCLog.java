package dragonshoard.api.core;

import java.net.URL;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class BCLog {

    public static final Logger logger = LogManager.getLogger("BuildCraft");

    private BCLog() {
    }

    /**
     * @deprecated The mod parameter is no longer used.
     */
    @Deprecated
    public static void logErrorAPI(String mod, Throwable error, Class<?> classFile) {
        logErrorAPI(error, classFile);
    }

    public static void logErrorAPI(Throwable error, Class<?> classFile) {
        StringBuilder message = new StringBuilder("API error! Please update your mods. Error: ");
        message.append(error);

        StackTraceElement[] stackTrace = error.getStackTrace();
        if (stackTrace.length > 0) {
            message.append(", ").append(stackTrace[0]);
        }

        logger.error(message.toString());

        if (classFile != null) {
            URL location = null;

            if (classFile.getProtectionDomain() != null
                    && classFile.getProtectionDomain().getCodeSource() != null) {
                location = classFile.getProtectionDomain().getCodeSource().getLocation();
            }

            message.append("API error: ")
                    .append(classFile.getSimpleName())
                    .append(" is loaded from ")
                    .append(location);

            logger.error(message.toString());
        }
    }

    /**
     * @deprecated Use {@link BuildCraftAPI#getVersion()} instead.
     */
    @Deprecated
    public static String getVersion() {
        return BuildCraftAPI.getVersion();
    }
}