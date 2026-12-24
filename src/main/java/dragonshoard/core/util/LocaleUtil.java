
package dragonshoard.core.util;

import dragonshoard.api.core.BCLog;
//import dragonshoard.api.mj.MjAPI;
import dragonshoard.core.config.BCLibConfig;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.IllegalFormatException;

import javax.annotation.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.core.Direction;

public class LocaleUtil {

    public static final boolean DEBUG = false;

    private static final Set<String> failedStrings = new HashSet<>();

    private static final NumberFormat FORMAT_FLUID = NumberFormat.getNumberInstance();
    private static final NumberFormat FORMAT_RF = NumberFormat.getIntegerInstance();

    private static String localeKeyFluidStatic;
    private static String localeKeyFluidFlow;
    private static String localeKeyFluidStaticCap;
    private static String localeKeyFluidStaticEmpty;
    private static String localeKeyFluidStaticFull;
    private static String localeKeyMjStatic;
    private static String localeKeyMjFlow;
    private static String localeKeyRfStatic;
    private static String localeKeyRfFlow;

    static {
        BCLibConfig.configChangeListeners.add(LocaleUtil::onConfigChanged);
        onConfigChanged();
    }

    public static void onConfigChanged() {
        boolean bucketStatic = BCLibConfig.useBucketsStatic;
        boolean bucketFlow = BCLibConfig.useBucketsFlow;
        String longName = BCLibConfig.useLongLocalizedName ? "long" : "short";
        String timeGap = BCLibConfig.displayTimeGap == BCLibConfig.TimeGap.SECONDS
                ? "seconds."
                : "";

        localeKeyFluidStatic = "buildcraft.fluid.static."
                + (bucketStatic ? "bucket." : "milli.") + longName;
        localeKeyFluidFlow = "buildcraft.fluid.flow."
                + (bucketFlow ? "bucket." : "milli.") + longName;
        localeKeyFluidStaticCap = "buildcraft.fluid.static.cap."
                + (bucketStatic ? "bucket." : "milli.") + longName;
        localeKeyFluidStaticEmpty = "buildcraft.fluid.empty."
                + (bucketFlow ? "bucket." : "milli.") + longName;
        localeKeyFluidStaticFull = "buildcraft.fluid.full."
                + (bucketFlow ? "bucket." : "milli.") + longName;
        localeKeyMjStatic = "buildcraft.mj.static." + longName;
        localeKeyMjFlow = "buildcraft.mj.flow." + timeGap + longName;
        localeKeyRfStatic = "buildcraft.rf.static." + longName;
        localeKeyRfFlow = "buildcraft.rf.flow." + timeGap + longName;
    }

    public static String localize(String key) {
        String localized = Component.translatable(key).getString();

        if (localized.equals(key)) {
            if (DEBUG && failedStrings.add(key)) {
                BCLog.logger.warn(
                        "[lib.locale] Attempted to localize '" + key
                                + "' but no localization existed!"
                );
            }
            return key;
        }

        return localized;
    }

    public static String localize(String key, Object... args) {
        String localized = Component.translatable(key).getString();

        if (localized.equals(key)) {
            if (DEBUG && failedStrings.add(key)) {
                BCLog.logger.warn(
                        "[lib.locale] Attempted to localize '" + key
                                + "' but no localization existed!"
                );
            }
            return key + " " + Arrays.toString(args);
        }

        try {
            return String.format(localized, args);
        } catch (IllegalFormatException exception) {
            return "Bad Format: " + exception.getMessage();
        }
    }

    public static boolean canLocalize(String key) {
        return !Component.translatable(key).getString().equals(key);
    }

    public static String localizeColour(DyeColor colour) {
        return localize("item.fireworksCharge." + colour.getName());
    }

    public static String localizeFacing(@Nullable Direction face) {
        return localize("direction." + (face == null ? "center" : face.getName()));
    }

    public static String localizeFluidStaticAmount(int fluidAmount) {
        return localizeFluidStaticAmount(fluidAmount, -1);
    }

    public static String localizeFluidStaticAmount(int fluidAmount, int capacity) {
        String amount;
        String cap;

        if (fluidAmount <= 0) {
            if (capacity > 0) {
                String formattedCapacity = BCLibConfig.useBucketsStatic
                        ? FORMAT_FLUID.format(capacity / 1000.0D)
                        : FORMAT_FLUID.format(capacity);

                return localize(localeKeyFluidStaticEmpty, formattedCapacity);
            }

            return localize("buildcraft.fluid.empty");
        }

        if (BCLibConfig.useBucketsStatic) {
            amount = FORMAT_FLUID.format(fluidAmount / 1000.0D);
            cap = FORMAT_FLUID.format(capacity / 1000.0D);
        } else {
            amount = FORMAT_FLUID.format(fluidAmount);
            cap = FORMAT_FLUID.format(capacity);
        }

        if (capacity == fluidAmount) {
            return localize(localeKeyFluidStaticFull, amount);
        }

        return localize(
                capacity > 0 ? localeKeyFluidStaticCap : localeKeyFluidStatic,
                amount,
                cap
        );
    }

    public static String localizeFluidFlow(int milliBucketsPerTick) {
        String amount = BCLibConfig.useBucketsFlow
                ? FORMAT_FLUID.format(milliBucketsPerTick / 50.0D)
                : FORMAT_FLUID.format(milliBucketsPerTick);

        return localize(localeKeyFluidFlow, amount);
    }
/*
    public static String localizeMj(long mj) {
        if (BCLibConfig.powerMode == BCLibConfig.PowerMode.DISPLAY_RF) {
            return localizeRf((int) (mj / MjAPI.getRfConversion().mjPerRf));
        }

        return localize(localeKeyMjStatic, MjAPI.formatMj(mj));
    }

    public static String localizeMjFlow(long mj) {
        if (BCLibConfig.powerMode == BCLibConfig.PowerMode.DISPLAY_RF) {
            return localizeRfFlow((int) (mj / MjAPI.getRfConversion().mjPerRf));
        }

        mj = BCLibConfig.displayTimeGap.convertTicksToGap(mj);
        return localize(localeKeyMjFlow, MjAPI.formatMj(mj));
    }*/

    public static String localizeRf(int rf) {
        return localize(localeKeyRfStatic, formatRf(rf));
    }

    public static String localizeRfFlow(int rf) {
        rf = BCLibConfig.displayTimeGap.convertTicksToGap(rf);
        return localize(localeKeyRfFlow, formatRf(rf));
    }

    public static String formatRf(int rf) {
        return FORMAT_RF.format(rf);
    }

    public static String localizeHeat(double heat) {
        return String.format("%.2f °C", heat);
    }
}
