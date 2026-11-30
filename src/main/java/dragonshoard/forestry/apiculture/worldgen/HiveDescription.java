package dragonshoard.forestry.apiculture.worldgen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.biome.Biome;

import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.hives.HiveManager;
import dragonshoard.forestry.api.apiculture.hives.IHiveDescription;
import dragonshoard.forestry.api.apiculture.hives.IHiveGen;
import dragonshoard.forestry.api.apiculture.hives.IHiveRegistry;
import dragonshoard.forestry.api.core.BiomeHelper;
import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.EnumTolerance;
import dragonshoard.forestry.apiculture.HiveConfig;
import dragonshoard.forestry.apiculture.genetics.BeeDefinition;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.binnie.extrabees.genetics.ExtraBeeDefinition;
import dragonshoard.forestry.apiculture.genetics.IBeeDefinition;
import dragonshoard.binnie.extrabees.utils.config.ConfigurationMain;

public enum HiveDescription implements IHiveDescription {

    FOREST(
            IHiveRegistry.HiveType.FOREST,
            3.0F,
            BeeDefinition.FOREST,
            HiveManager.genHelper.tree()
    ) {
        @Override
        public void postGen(Level level, Random random, BlockPos pos) {
            super.postGen(level, random, pos);
            postGenFlowers(level, random, pos, flowerStates);
        }
    },

    MEADOWS(
            IHiveRegistry.HiveType.MEADOWS,
            1.0F,
            BeeDefinition.MEADOWS,
            HiveManager.genHelper.ground(Blocks.DIRT, Blocks.GRASS_BLOCK)
    ) {
        @Override
        public void postGen(Level level, Random random, BlockPos pos) {
            super.postGen(level, random, pos);
            postGenFlowers(level, random, pos, flowerStates);
        }
    },

    DESERT(
            IHiveRegistry.HiveType.DESERT,
            1.0F,
            BeeDefinition.MODEST,
            HiveManager.genHelper.ground(
                    Blocks.DIRT,
                    Blocks.GRASS_BLOCK,
                    Blocks.SAND,
                    Blocks.SANDSTONE
            )
    ) {
        @Override
        public void postGen(Level level, Random random, BlockPos pos) {
            super.postGen(level, random, pos);
            postGenFlowers(level, random, pos, cactusStates);
        }
    },

    JUNGLE(
            IHiveRegistry.HiveType.JUNGLE,
            6.0F,
            BeeDefinition.TROPICAL,
            HiveManager.genHelper.tree()
    ),

    END(
            IHiveRegistry.HiveType.END,
            2.0F,
            BeeDefinition.ENDED,
            HiveManager.genHelper.ground(
                    Blocks.END_STONE,
                    Blocks.END_STONE_BRICKS
            )
    ) {
        @Override
        public boolean isGoodBiome(Holder<Biome> biome) {
            return biome.is(BiomeTags.IS_END);
        }
    },

    SNOW(
            IHiveRegistry.HiveType.SNOW,
            2.0F,
            BeeDefinition.WINTRY,
            HiveManager.genHelper.ground(
                    Blocks.DIRT,
                    Blocks.GRASS_BLOCK,
                    Blocks.SNOW_BLOCK
            )
    ) {
        @Override
        public void postGen(Level level, Random random, BlockPos pos) {
            BlockPos posAbove = pos.above();

            if (level.isEmptyBlock(posAbove)) {
                level.setBlock(
                        posAbove,
                        Blocks.SNOW.defaultBlockState(),
                        Constants.FLAG_BLOCK_SYNC
                );
            }

            postGenFlowers(level, random, pos, flowerStates);
        }
    },

    SWAMP(
            IHiveRegistry.HiveType.SWAMP,
            2.0F,
            BeeDefinition.MARSHY,
            HiveManager.genHelper.ground(
                    Blocks.DIRT,
                    Blocks.GRASS_BLOCK
            )
    ) {
        @Override
        public void postGen(Level level, Random random, BlockPos pos) {
            super.postGen(level, random, pos);
            postGenFlowers(level, random, pos, mushroomStates);
        }
    },
    
    WATER(
            IHiveRegistry.HiveType.WATER,
            ConfigurationMain.getWaterHiveRate(),
            ExtraBeeDefinition.WATER,
            new HiveGenWater()
    ),

    ROCK(
            IHiveRegistry.HiveType.ROCK,
            ConfigurationMain.getRockHiveRate() * 3,
            ExtraBeeDefinition.ROCK,
            new HiveGenRock()
    ),

    NETHER(
            IHiveRegistry.HiveType.NETHER,
            ConfigurationMain.getNetherHiveRate() * 3,
            ExtraBeeDefinition.BASALT,
            new HiveGenNether()
    ) {
        @Override
        public boolean isGoodBiome(Holder<Biome> biome) {
            return biome.is(BiomeTags.IS_NETHER)
                    && !HiveConfig.isBlacklisted(hiveType, biome);
        }
    },

    MARBLE(
            IHiveRegistry.HiveType.MARBLE,
            ConfigurationMain.getMarbleHiveRate() * 10,
            ExtraBeeDefinition.MARBLE,
            new HiveGenMarble()
    );

    private static final IHiveGen groundGen =
            HiveManager.genHelper.ground(
                    Blocks.DIRT,
                    Blocks.GRASS_BLOCK,
                    Blocks.SNOW_BLOCK,
                    Blocks.SAND,
                    Blocks.SANDSTONE
            );

    private static final List<BlockState> flowerStates = new ArrayList<>();
    private static final List<BlockState> mushroomStates = new ArrayList<>();

    private static final List<BlockState> cactusStates =
            Collections.singletonList(Blocks.CACTUS.defaultBlockState());

    static {
        flowerStates.add(Blocks.DANDELION.defaultBlockState());
        flowerStates.add(Blocks.POPPY.defaultBlockState());
        flowerStates.add(Blocks.BLUE_ORCHID.defaultBlockState());
        flowerStates.add(Blocks.ALLIUM.defaultBlockState());
        flowerStates.add(Blocks.AZURE_BLUET.defaultBlockState());
        flowerStates.add(Blocks.RED_TULIP.defaultBlockState());
        flowerStates.add(Blocks.ORANGE_TULIP.defaultBlockState());
        flowerStates.add(Blocks.WHITE_TULIP.defaultBlockState());
        flowerStates.add(Blocks.PINK_TULIP.defaultBlockState());
        flowerStates.add(Blocks.OXEYE_DAISY.defaultBlockState());
        flowerStates.add(Blocks.CORNFLOWER.defaultBlockState());
        flowerStates.add(Blocks.LILY_OF_THE_VALLEY.defaultBlockState());
        flowerStates.add(Blocks.WITHER_ROSE.defaultBlockState());

        mushroomStates.add(Blocks.RED_MUSHROOM.defaultBlockState());
        mushroomStates.add(Blocks.BROWN_MUSHROOM.defaultBlockState());
    }

    private final BlockState blockState;
    private final float genChance;
    private final IBeeGenome beeGenome;
    private final IHiveGen hiveGen;
    private final IHiveRegistry.HiveType hiveType;

    HiveDescription(
            IHiveRegistry.HiveType hiveType,
            float genChance,
            BeeDefinition beeTemplate,
            IHiveGen hiveGen
    ) {
    	this.blockState =
    	        BlockRegistration.BEEHIVES.get().getStateForType(hiveType);
        this.genChance = genChance;
        this.beeGenome = beeTemplate.getGenome();
        this.hiveGen = hiveGen;
        this.hiveType = hiveType;
    }

    @Override
    public IHiveGen getHiveGen() {
        return hiveGen;
    }

    @Override
    public BlockState getBlockState() {
        return blockState;
    }

    @Override
    public boolean isGoodBiome(Holder<Biome> biome) {
        boolean isHellish = biome.unwrapKey()
                .map(BiomeHelper::isBiomeHellish)
                .orElse(false);

        return !isHellish && !HiveConfig.isBlacklisted(hiveType, biome);
    }

    @Override
    public boolean isGoodHumidity(EnumHumidity humidity) {
        EnumHumidity idealHumidity =
                beeGenome.getPrimary().getHumidity();

        EnumTolerance humidityTolerance =
                beeGenome.getToleranceHumid();

        return AlleleManager.climateHelper.isWithinLimits(
                humidity,
                idealHumidity,
                humidityTolerance
        );
    }

    @Override
    public boolean isGoodTemperature(EnumTemperature temperature) {
        EnumTemperature idealTemperature =
                beeGenome.getPrimary().getTemperature();

        EnumTolerance temperatureTolerance =
                beeGenome.getToleranceTemp();

        return AlleleManager.climateHelper.isWithinLimits(
                temperature,
                idealTemperature,
                temperatureTolerance
        );
    }

    @Override
    public float getGenChance() {
        return genChance;
    }

    @Override
    public void postGen(Level level, Random random, BlockPos pos) {
    }

    protected static void postGenFlowers(
            Level level,
            Random random,
            BlockPos hivePos,
            List<BlockState> plantStates
    ) {
        if (plantStates.isEmpty()) {
            return;
        }

        int plantedCount = 0;

        for (int i = 0; i < 10; i++) {
            int xOffset = random.nextInt(8) - 4;
            int zOffset = random.nextInt(8) - 4;

            BlockPos blockPos = hivePos.offset(xOffset, 0, zOffset);

            if ((xOffset == 0 && zOffset == 0)
                    || !level.hasChunkAt(blockPos)) {
                continue;
            }

            blockPos = groundGen.getPosForHive(
                    level,
                    blockPos.getX(),
                    blockPos.getZ()
            );

            if (blockPos == null || !level.hasChunkAt(blockPos)) {
                continue;
            }

            BlockState state =
                    plantStates.get(random.nextInt(plantStates.size()));

            Block block = state.getBlock();

            if (!state.canSurvive(level, blockPos)) {
                continue;
            }

            level.setBlock(
                    blockPos,
                    state,
                    Constants.FLAG_BLOCK_SYNC
            );

            plantedCount++;

            if (plantedCount >= 3) {
                break;
            }
        }
    }
}