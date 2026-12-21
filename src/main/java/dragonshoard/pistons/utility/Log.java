package dragonshoard.pistons.utility;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

public final class Log {

    private static final Logger LOGGER = LogUtils.getLogger();

    private Log() {
    }

    public static void all(Object object) {
        debug(object);
    }

    public static void debug(Object object) {
        LOGGER.debug("{}", object);
    }

    public static void error(Object object) {
        LOGGER.error("{}", object);
    }

    public static void fatal(Object object) {
        LOGGER.error("{}", object);
    }

    public static void info(Object object) {
        LOGGER.info("{}", object);
    }

    public static void off(Object object) {
        // Intentionally does not log.
    }

    public static void trace(Object object) {
        LOGGER.trace("{}", object);
    }

    public static void warn(Object object) {
        LOGGER.warn("{}", object);
    }
}