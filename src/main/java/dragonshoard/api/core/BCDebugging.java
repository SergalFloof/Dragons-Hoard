package dragonshoard.api.core;

import java.util.Locale;

public class BCDebugging {

    private static final DebugStatus DEBUG_STATUS;

    public enum DebugStatus {
        NONE,
        ENABLE,
        LOGGING_ONLY,
        ALL
    }

    enum DebugLevel {
        LOG,
        COMPLEX;

        final String name;
        boolean isAllOn;

        DebugLevel() {
            this.name = name().toLowerCase(Locale.ROOT);
        }
    }

    static {
        boolean isDev = false;

        try {
            Class.forName("net.minecraft.client.Minecraft");
            isDev = true;
            BCLog.logger.info("[debugger] Development environment detected.");
        } catch (Throwable ignored) {
            BCLog.logger.info("[debugger] Not a dev environment!");
        }

        String value = System.getProperty("buildcraft.debug");

        if ("enable".equals(value)) {
            DEBUG_STATUS = DebugStatus.ENABLE;
        } else if ("all".equals(value)) {
            DEBUG_STATUS = DebugStatus.ALL;
        } else if ("disable".equals(value)) {
            DEBUG_STATUS = DebugStatus.NONE;
        } else if ("log".equals(value)) {
            DEBUG_STATUS = DebugStatus.LOGGING_ONLY;
        } else if (isDev) {
            DEBUG_STATUS = DebugStatus.ENABLE;
        } else {
            DEBUG_STATUS = DebugStatus.NONE;
        }

        if (DEBUG_STATUS == DebugStatus.ALL) {
            BCLog.logger.info("[debugger] Debugging automatically enabled for ALL of BuildCraft. Prepare for log spam.");
        } else if (DEBUG_STATUS == DebugStatus.LOGGING_ONLY) {
            BCLog.logger.info("[debugger] Debugging automatically enabled for some non-spammy parts of BuildCraft.");
        } else if (DEBUG_STATUS == DebugStatus.ENABLE) {
            BCLog.logger.info("[debugger] Debugging not automatically enabled for all of BuildCraft. Logging all possible debug options.");
            BCLog.logger.info("To enable only logging messages, add \"-Dbuildcraft.debug=log\" to your launch VM arguments.");
            BCLog.logger.info("To enable ALL debugging, add \"-Dbuildcraft.debug=all\" to your launch VM arguments.");
            BCLog.logger.info("To disable this message and all future ones, add \"-Dbuildcraft.debug=disable\" to your launch VM arguments.");
        }

        DebugLevel.COMPLEX.isAllOn = DEBUG_STATUS == DebugStatus.ALL;
        DebugLevel.LOG.isAllOn = DEBUG_STATUS == DebugStatus.ALL
                || DEBUG_STATUS == DebugStatus.LOGGING_ONLY;
    }

    public static boolean shouldDebugComplex(String option) {
        return shouldDebug(option, DebugLevel.COMPLEX);
    }

    public static boolean shouldDebugLog(String option) {
        return shouldDebug(option, DebugLevel.LOG);
    }

    private static boolean shouldDebug(String option, DebugLevel type) {
        String property = getProp(option);
        String actual = System.getProperty(property);

        if ("false".equals(actual)) {
            BCLog.logger.info("[debugger] Debugging manually disabled for \"{}\" ({}).", option, type);
            return false;
        }

        if ("true".equals(actual)) {
            BCLog.logger.info("[debugger] Debugging enabled for \"{}\" ({}).", option, type);
            return true;
        }

        if (type.isAllOn) {
            BCLog.logger.info("[debugger] Debugging automatically enabled for \"{}\" ({}).", option, type);
            return true;
        }

        if ("complex".equals(actual) || type.name.equals(actual)) {
            BCLog.logger.info("[debugger] Debugging enabled for \"{}\" ({}).", option, type);
            return true;
        }

        if (DEBUG_STATUS != DebugStatus.NONE) {
            BCLog.logger.info(
                    "[debugger] To enable debugging for {} add the option \"-D{}=true\" to your launch config as a VM argument ({}).",
                    option, property, type
            );
        }

        return false;
    }

    private static String getProp(String option) {
        return "buildcraft." + option + ".debug";
    }
}