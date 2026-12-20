package dragonshoard.arboretum.core.worldgen;

import dragonshoard.arboretum.core.config.Config;
import net.minecraft.world.level.Level;

/**
 * Forestry ore world-generation definitions.
 *
 * Ore placement is handled by registered configured and placed features.
 */
public final class WorldGenerator {

    /** Temporary switch for broad natural-generation testing. */
    public static final boolean TEST_MODE = false;

    private WorldGenerator() {
    }

    /**
     * Returns whether Forestry ore generation is enabled in this dimension.
     */
    public static boolean isValidDimension(Level level) {
        return Config.isValidOreDim(
                level.dimension().location().hashCode()
        );
    }

    /**
     * Checks the individual ore generation settings.
     */
    public static boolean isOreEnabled(String ore) {
        return switch (ore) {
            case "apatite" -> Config.generateApatiteOre;
            case "copper" -> Config.generateCopperOre;
            case "tin" -> Config.generateTinOre;
            default -> false;
        };
    }
}