package dragonshoard.forestry.core.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import dragonshoard.forestry.core.blocks.BlockRegistryCore;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.ModuleCore;

/**
 * Forestry ore world-generation definitions.
 *
 * Ore placement is handled by registered configured and placed features.
 */
public final class WorldGenerator {

    /** Temporary switch for broad natural-generation testing. */
    public static final boolean TEST_MODE = true;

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