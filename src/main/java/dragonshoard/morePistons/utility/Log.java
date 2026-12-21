package com.jiraiyah.morePistons.utility;

import com.jiraiyah.morePistons.MorePistons;

public final class Log {

    private Log() {
    }

    public static void all(Object object) {
        debug(object);
    }

    public static void debug(Object object) {
        MorePistons.LOGGER.debug("{}", object);
    }

    public static void error(Object object) {
        MorePistons.LOGGER.error("{}", object);
    }

    public static void fatal(Object object) {
        MorePistons.LOGGER.error("{}", object);
    }

    public static void info(Object object) {
        MorePistons.LOGGER.info("{}", object);
    }

    public static void off(Object object) {
        // Intentionally does not log, matching the old OFF level.
    }

    public static void trace(Object object) {
        MorePistons.LOGGER.trace("{}", object);
    }

    public static void warn(Object object) {
        MorePistons.LOGGER.warn("{}", object);
    }
}