package dragonshoard.core.config;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import dragonshoard.core.chunkload.IChunkLoadingTile;
import net.minecraft.core.Direction;

public class BCLibConfig {

    public static File guiConfigFile = null;

    public static boolean useColouredLabels = true;
    public static boolean useHighContrastLabelColours = false;
    public static boolean colourBlindMode = false;
    public static int itemLifespan = 60;
    public static boolean useBucketsStatic = true;
    public static boolean useBucketsFlow = true;
    public static boolean useLongLocalizedName = false;
    public static boolean useSwappableSprites = true;
    public static boolean enableAnimatedSprites = true;
    public static int maxGuideSearchCount = 1200;

    public static TimeGap displayTimeGap = TimeGap.SECONDS;
    public static RenderRotation rotateTravelingItems = RenderRotation.ENABLED;
    public static ChunkLoaderType chunkLoadingType = ChunkLoaderType.AUTO;
    public static ChunkLoaderLevel chunkLoadingLevel = ChunkLoaderLevel.SELF_TILES;

    public static boolean guideShowDetail = false;
    public static int guideItemSearchLimit = 10000;

    //public static MjRfConversion mjRfConversion = MjRfConversion.createDefault();
    public static PowerMode powerMode = PowerMode.MJ_ONLY;

    public static final List<Runnable> configChangeListeners = new ArrayList<>();

    public static void refreshConfigs() {
        for (Runnable listener : configChangeListeners) {
            listener.run();
        }
    }

    public enum TimeGap {
        TICKS(1),
        SECONDS(20);

        private final int ticksInGap;

        TimeGap(int ticksInGap) {
            this.ticksInGap = ticksInGap;
        }

        public int convertTicksToGap(int ticks) {
            return ticks * ticksInGap;
        }

        public long convertTicksToGap(long ticks) {
            return ticks * ticksInGap;
        }

        public float convertTicksToGap(float ticks) {
            return ticks * ticksInGap;
        }

        public double convertTicksToGap(double ticks) {
            return ticks * ticksInGap;
        }
    }

    public enum RenderRotation {
        DISABLED {
            @Override
            public Direction changeFacing(Direction direction) {
                return Direction.EAST;
            }
        },

        HORIZONTALS_ONLY {
            @Override
            public Direction changeFacing(Direction direction) {
                return direction.getAxis() == Direction.Axis.Y
                        ? Direction.EAST
                        : direction;
            }
        },

        ENABLED {
            @Override
            public Direction changeFacing(Direction direction) {
                return direction;
            }
        };

        public abstract Direction changeFacing(Direction direction);
    }

    public enum ChunkLoaderType {
        ON,
        AUTO,
        OFF
    }

    public enum ChunkLoaderLevel {
        NONE,
        STRICT_TILES,
        SELF_TILES,
        ALL_TILES;

        public boolean canLoad(IChunkLoadingTile.LoadType loadType) {
            switch (this) {
                case NONE:
                    return false;

                case STRICT_TILES:
                    return loadType == IChunkLoadingTile.LoadType.HARD;

                case SELF_TILES:
                case ALL_TILES:
                    return true;
            }

            throw new IllegalStateException("Unknown ChunkLoaderLevel " + this);
        }
    }

    public enum PowerMode {
        MJ_ONLY(false),
        MJ_AUTOCONVERT_RF(true),
        DISPLAY_RF(true);

        final boolean autoconvert;

        PowerMode(boolean autoconvert) {
            this.autoconvert = autoconvert;
        }
    }
/*
    public static final class MjToRfStatus implements IMjToRfStatus {

        @Override
        public MjRfConversion getConversion() {
            return mjRfConversion;
        }

        @Override
        public boolean isAutoconvertEnabled() {
            return powerMode.autoconvert;
        }
    }*/
}