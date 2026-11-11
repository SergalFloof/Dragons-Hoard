
package dragonshoard.forestry.apiculture.worldgen;

import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.core.worldgen.WorldGenerator;

public abstract class HiveDecorator {

    private HiveDecorator() {
    }

    public static void decorateHives(
            Level level,
            Random rand,
            int chunkX,
            int chunkZ,
            boolean hasVillageGenerated) {

        decorateHives(level, rand, chunkX, chunkZ);
    }

    public static void decorateHives(
            Level level,
            Random rand,
            int chunkX,
            int chunkZ) {

        List<Hive> hives = dragonshoard.forestry.apiculture.ModuleApiculture
                .getHiveRegistry()
                .getHives();

        if (hives.isEmpty()) {
            return;
        }

        if (!WorldGenerator.TEST_MODE && Config.generateBeehivesDebug) {
            decorateHivesDebug(level, rand, chunkX, chunkZ, hives);
            return;
        }

        int worldX = (chunkX << 4) + 8;
        int worldZ = (chunkZ << 4) + 8;

        Collections.shuffle(hives, rand);

        for (int tries = 0; tries < hives.size() / 2; tries++) {
            int x = worldX + rand.nextInt(16);
            int z = worldZ + rand.nextInt(16);

            BlockPos pos = new BlockPos(x, 0, z);

            if (!level.hasChunkAt(pos)) {
                Log.error("Tried to generate a hive in an unloaded area.");
                return;
            }

            Holder<Biome> biomeHolder = level.getBiome(pos);
            Biome biome = biomeHolder.value();

            EnumHumidity humidity = EnumHumidity.getFromValue(
                    biome.getModifiedClimateSettings().downfall()
            );

            for (Hive hive : hives) {
                double chance = WorldGenerator.TEST_MODE
                        ? 100.0D
                        : hive.genChance()
                                * Config.getBeehivesAmount()
                                * hives.size() / 8.0F;

                if (chance < rand.nextFloat() * 100.0F) {
                    continue;
                }

                if (!WorldGenerator.TEST_MODE
                        && (!hive.isGoodBiome(biomeHolder)
                        || !hive.isGoodHumidity(humidity))) {
                    continue;
                }

                if (tryGenHive(level, rand, x, z, hive)) {
                    return;
                }
            }
        }
    }

    private static void decorateHivesDebug(
            Level level,
            Random rand,
            int chunkX,
            int chunkZ,
            List<Hive> hives) {

        int worldX = (chunkX << 4) + 8;
        int worldZ = (chunkZ << 4) + 8;

        BlockPos biomePos = new BlockPos(worldX, 0, worldZ);

        if (!level.hasChunkAt(biomePos)) {
            return;
        }

        Holder<Biome> biomeHolder = level.getBiome(biomePos);
        Biome biome = biomeHolder.value();

        EnumHumidity humidity = EnumHumidity.getFromValue(
                biome.getModifiedClimateSettings().downfall()
        );

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                Collections.shuffle(hives, rand);

                for (Hive hive : hives) {
                    if (!WorldGenerator.TEST_MODE
                            && (!hive.isGoodBiome(biomeHolder)
                            || !hive.isGoodHumidity(humidity))) {
                        continue;
                    }

                    tryGenHive(
                            level,
                            rand,
                            worldX + x,
                            worldZ + z,
                            hive
                    );
                }
            }
        }
    }

    public static boolean tryGenHive(
            Level level,
            Random rand,
            int x,
            int z,
            Hive hive) {

        BlockPos hivePos = hive.getPosForHive(level, x, z);

        if (hivePos == null || !level.hasChunkAt(hivePos)) {
            return false;
        }

        if (!hive.canReplace(level, hivePos)) {
            return false;
        }

        Biome biome = level.getBiome(hivePos).value();

        EnumTemperature temperature = EnumTemperature.getFromValue(
                biome.getBaseTemperature()
        );

        if (!WorldGenerator.TEST_MODE
                && !hive.isGoodTemperature(temperature)) {
            return false;
        }

        if (!hive.isValidLocation(level, hivePos)) {
            return false;
        }

        return setHive(level, rand, hivePos, hive);
    }

    private static boolean setHive(
            Level level,
            Random rand,
            BlockPos pos,
            Hive hive) {

        var hiveState = hive.getHiveBlockState();
        var hiveBlock = hiveState.getBlock();

        boolean placed = level.setBlock(
                pos,
                hiveState,
                Constants.FLAG_BLOCK_SYNC
        );

        if (!placed) {
            return false;
        }

        var placedState = level.getBlockState(pos);

        if (placedState.getBlock() != hiveBlock) {
            return false;
        }

        if (!Config.generateBeehivesDebug) {
            hive.postGen(level, rand, pos);
        }

        if (Config.logHivePlacement) {
            Log.info("Placed {} at {}", hive, pos);
        }

        return true;
    }
}
